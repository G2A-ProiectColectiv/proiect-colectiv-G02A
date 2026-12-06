package ro.rentalplatform.rentalrequest.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.common.domain.BlockReason;
import ro.rentalplatform.common.dto.PageResponse;
import ro.rentalplatform.common.exception.ConflictException;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.rentalrequest.domain.RentalRequest;
import ro.rentalplatform.rentalrequest.domain.RequestStatus;
import ro.rentalplatform.rentalrequest.dto.ModerationRequestDetails;
import ro.rentalplatform.rentalrequest.dto.ModerationRequestFilter;
import ro.rentalplatform.rentalrequest.dto.ModerationRequestSummary;
import ro.rentalplatform.rentalrequest.event.RequestBlockedEvent;
import ro.rentalplatform.rentalrequest.event.RequestUnblockedEvent;
import ro.rentalplatform.rentalrequest.event.RequestsDeletedEvent;
import ro.rentalplatform.rentalrequest.repository.AdminRequestSpecifications;
import ro.rentalplatform.rentalrequest.repository.RentalRequestRepository;
import ro.rentalplatform.user.domain.User;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
public class RequestModerationServiceImpl implements RequestModerationService {

    private final RentalRequestRepository requestRepository;
    private final AdminRequestStatusPolicy statusPolicy;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;

    public RequestModerationServiceImpl(RentalRequestRepository requestRepository,
                                        AdminRequestStatusPolicy statusPolicy,
                                        ApplicationEventPublisher eventPublisher,
                                        Clock clock) {
        this.requestRepository = requestRepository;
        this.statusPolicy = statusPolicy;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ModerationRequestSummary> search(ModerationRequestFilter filter, Pageable pageable) {
        Page<ModerationRequestSummary> page = requestRepository
                .findAll(AdminRequestSpecifications.fromFilter(filter), pageable)
                .map(RequestModerationServiceImpl::toSummary);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public ModerationRequestDetails getById(Long id) {
        return toDetails(findOrThrow(id));
    }

    @Override
    @Transactional
    public void block(Long id, BlockReason reason, String comment, Long adminId) {
        RentalRequest request = findOrThrow(id);
        ensureTransitionAllowed(request.getStatus(), RequestStatus.BLOCKED);

        String trimmedComment = blankToNull(comment);
        request.setStatus(RequestStatus.BLOCKED);
        request.setBlockReason(reason);
        request.setBlockComment(trimmedComment);
        request.setBlockedAt(Instant.now(clock));
        request.setBlockedBy(adminId);
        RentalRequest saved = requestRepository.save(request);

        eventPublisher.publishEvent(new RequestBlockedEvent(
                saved.getId(),
                saved.getTitle(),
                saved.getTenant().getId(),
                reason,
                trimmedComment
        ));
    }

    @Override
    @Transactional
    public void unblock(Long id, Long adminId) {
        RentalRequest request = findOrThrow(id);
        ensureTransitionAllowed(request.getStatus(), RequestStatus.ACTIVE);

        request.setStatus(RequestStatus.ACTIVE);
        request.setBlockReason(null);
        request.setBlockComment(null);
        request.setBlockedAt(null);
        request.setBlockedBy(null);
        RentalRequest saved = requestRepository.save(request);

        eventPublisher.publishEvent(new RequestUnblockedEvent(
                saved.getId(),
                saved.getTitle(),
                saved.getTenant().getId()
        ));
    }

    @Override
    @Transactional
    public void delete(Long id, BlockReason reason, Long adminId) {
        RentalRequest request = findOrThrow(id);
        ensureTransitionAllowed(request.getStatus(), RequestStatus.DELETED);

        request.setStatus(RequestStatus.DELETED);
        request.setBlockReason(reason);
        request.setBlockedBy(adminId);
        RentalRequest saved = requestRepository.save(request);

        eventPublisher.publishEvent(new RequestsDeletedEvent(List.of(saved.getId())));
    }

    private RentalRequest findOrThrow(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cererea nu a fost găsită."));
    }

    private void ensureTransitionAllowed(RequestStatus from, RequestStatus to) {
        if (!statusPolicy.isAllowed(from, to)) {
            throw new ConflictException(
                    "Tranziția de status din " + from + " în " + to + " nu este permisă."
            );
        }
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private static ModerationRequestSummary toSummary(RentalRequest request) {
        User tenant = request.getTenant();
        return new ModerationRequestSummary(
                request.getId(),
                request.getTitle(),
                new ModerationRequestSummary.Tenant(
                        tenant.getId(),
                        tenant.getFirstName(),
                        tenant.getLastName(),
                        tenant.getEmail()
                ),
                request.getCity(),
                request.getBudgetMin(),
                request.getBudgetMax(),
                request.getCurrency(),
                request.getStatus(),
                request.getCreatedAt()
        );
    }

    private static ModerationRequestDetails toDetails(RentalRequest request) {
        User tenant = request.getTenant();
        return new ModerationRequestDetails(
                request.getId(),
                request.getTitle(),
                request.getDescription(),
                request.getDesiredType(),
                request.getBudgetMin(),
                request.getBudgetMax(),
                request.getCurrency(),
                request.getCity(),
                request.getArea(),
                request.getRooms(),
                request.getDesiredFrom(),
                request.getStatus(),
                request.getGoogleMapsUrl(),
                request.getCenterLatitude(),
                request.getCenterLongitude(),
                request.getRadiusKm(),
                new ModerationRequestDetails.Tenant(
                        tenant.getId(),
                        tenant.getFirstName(),
                        tenant.getLastName(),
                        tenant.getAvatarUrl(),
                        tenant.getPhone(),
                        tenant.getEmail()
                ),
                request.getCreatedAt(),
                request.getUpdatedAt(),
                request.getBlockReason(),
                request.getBlockComment(),
                request.getBlockedAt()
        );
    }
}
