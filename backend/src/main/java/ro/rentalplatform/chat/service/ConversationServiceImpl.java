package ro.rentalplatform.chat.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.chat.domain.Conversation;
import ro.rentalplatform.chat.domain.ConversationTargetType;
import ro.rentalplatform.chat.domain.ConversationUserState;
import ro.rentalplatform.chat.domain.ConversationUserStateId;
import ro.rentalplatform.chat.dto.ConversationDto;
import ro.rentalplatform.chat.dto.ConversationSummaryDto;
import ro.rentalplatform.chat.dto.LastMessageDto;
import ro.rentalplatform.chat.dto.ParticipantDto;
import ro.rentalplatform.chat.dto.StartConversationRequest;
import ro.rentalplatform.chat.mapper.ChatMapper;
import ro.rentalplatform.chat.policy.ConversationAccess;
import ro.rentalplatform.chat.policy.ConversationAccessPolicy;
import ro.rentalplatform.chat.repository.ConversationRepository;
import ro.rentalplatform.chat.repository.ConversationSummaryProjection;
import ro.rentalplatform.chat.repository.ConversationUserStateRepository;
import ro.rentalplatform.chat.target.ConversationTarget;
import ro.rentalplatform.chat.target.ConversationTargetResolvers;
import ro.rentalplatform.common.dto.PageResponse;
import ro.rentalplatform.common.exception.ConflictException;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.security.CurrentUserProvider;
import ro.rentalplatform.user.dto.UserDto;
import ro.rentalplatform.user.service.UserService;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ConversationServiceImpl implements ConversationService {

    private final ConversationRepository conversationRepository;
    private final ConversationUserStateRepository stateRepository;
    private final ConversationTargetResolvers targetResolvers;
    private final ConversationAccessPolicy accessPolicy;
    private final CurrentUserProvider currentUserProvider;
    private final UserService userService;
    private final ChatMapper chatMapper;

    public ConversationServiceImpl(ConversationRepository conversationRepository,
                                   ConversationUserStateRepository stateRepository,
                                   ConversationTargetResolvers targetResolvers,
                                   ConversationAccessPolicy accessPolicy,
                                   CurrentUserProvider currentUserProvider,
                                   UserService userService,
                                   ChatMapper chatMapper) {
        this.conversationRepository = conversationRepository;
        this.stateRepository = stateRepository;
        this.targetResolvers = targetResolvers;
        this.accessPolicy = accessPolicy;
        this.currentUserProvider = currentUserProvider;
        this.userService = userService;
        this.chatMapper = chatMapper;
    }

    @Override
    @Transactional
    public StartResult start(StartConversationRequest request) {
        Long userId = currentUserId();
        ConversationTargetType type = request.listingId() != null
                ? ConversationTargetType.LISTING : ConversationTargetType.REQUEST;
        Long targetId = request.listingId() != null ? request.listingId() : request.requestId();

        ConversationTarget target = targetResolvers.forType(type).resolveForStart(targetId, userId);

        boolean created = false;
        Conversation conversation = findExisting(target).orElse(null);
        if (conversation == null) {
            if (!target.active()) {
                throw new ConflictException("Nu se poate porni o conversație pentru un element inactiv.");
            }
            created = insert(target) == 1;
            conversation = findExisting(target)
                    .orElseThrow(() -> new IllegalStateException("Conversația nu a putut fi creată."));
        }

        showAgain(conversation.getId(), userId);
        ConversationAccess access = accessPolicy.evaluate(conversation.getId(), userId);
        return new StartResult(chatMapper.toConversationDto(access), created);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ConversationSummaryDto> list(Pageable pageable) {
        Long userId = currentUserId();
        Page<ConversationSummaryProjection> page = conversationRepository.findSummaries(userId, pageable);

        Set<Long> otherIds = page.getContent().stream()
                .map(row -> userId.equals(row.getTenantId()) ? row.getLandlordId() : row.getTenantId())
                .collect(Collectors.toSet());
        Map<Long, ParticipantDto> participants = participantsById(otherIds);

        return PageResponse.from(page.map(row -> toSummary(row, userId, participants)));
    }

    @Override
    @Transactional(readOnly = true)
    public ConversationDto get(Long id) {
        return chatMapper.toConversationDto(accessPolicy.evaluate(id, currentUserId()));
    }

    @Override
    @Transactional
    public void hide(Long id) {
        Long userId = currentUserId();
        accessPolicy.requireParticipant(id, userId);
        stateOf(id, userId).setHidden(true);
    }

    @Override
    @Transactional
    public void block(Long id) {
        Long userId = currentUserId();
        accessPolicy.requireParticipant(id, userId);
        stateOf(id, userId).setBlocked(true);
    }

    @Override
    @Transactional
    public void unblock(Long id) {
        Long userId = currentUserId();
        accessPolicy.requireParticipant(id, userId);
        stateOf(id, userId).setBlocked(false);
    }

    private Optional<Conversation> findExisting(ConversationTarget target) {
        return target.type() == ConversationTargetType.LISTING
                ? conversationRepository.findByListingIdAndTenantIdAndLandlordId(
                        target.id(), target.tenantId(), target.landlordId())
                : conversationRepository.findByRequestIdAndTenantIdAndLandlordId(
                        target.id(), target.tenantId(), target.landlordId());
    }

    private int insert(ConversationTarget target) {
        return target.type() == ConversationTargetType.LISTING
                ? conversationRepository.insertForListing(target.tenantId(), target.landlordId(), target.id())
                : conversationRepository.insertForRequest(target.tenantId(), target.landlordId(), target.id());
    }

    /** O conversație ascunsă devine din nou vizibilă când utilizatorul o redeschide (CHAT-03). */
    private void showAgain(Long conversationId, Long userId) {
        stateRepository.findById(new ConversationUserStateId(conversationId, userId))
                .ifPresent(state -> state.setHidden(false));
    }

    private ConversationUserState stateOf(Long conversationId, Long userId) {
        return stateRepository.findById(new ConversationUserStateId(conversationId, userId))
                .orElseGet(() -> stateRepository.save(new ConversationUserState(conversationId, userId)));
    }

    private ConversationSummaryDto toSummary(ConversationSummaryProjection row, Long userId,
                                             Map<Long, ParticipantDto> participants) {
        Long otherId = userId.equals(row.getTenantId()) ? row.getLandlordId() : row.getTenantId();
        ConversationTargetType type = row.getListingId() != null
                ? ConversationTargetType.LISTING : ConversationTargetType.REQUEST;
        Long targetId = row.getListingId() != null ? row.getListingId() : row.getRequestId();
        ConversationTarget target = targetResolvers.forType(type).describe(targetId);

        LastMessageDto lastMessage = row.getLastMessageBody() == null ? null
                : new LastMessageDto(row.getLastMessageBody(), row.getLastMessageSenderId(),
                        row.getLastMessageCreatedAt());

        return new ConversationSummaryDto(row.getId(), chatMapper.toTargetDto(target), participants.get(otherId),
                lastMessage, row.getUnreadCount(), row.getLastMessageAt());
    }

    private Map<Long, ParticipantDto> participantsById(Collection<Long> ids) {
        List<UserDto> users = userService.findByIds(ids);
        List<ParticipantDto> participants = chatMapper.toParticipants(users);
        return participants.stream().collect(Collectors.toMap(ParticipantDto::id, Function.identity()));
    }

    private Long currentUserId() {
        return currentUserProvider.getCurrentUserId()
                .orElseThrow(() -> new NotFoundException("Utilizatorul nu a fost găsit."));
    }
}
