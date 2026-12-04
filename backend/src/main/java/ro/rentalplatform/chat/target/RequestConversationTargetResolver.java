package ro.rentalplatform.chat.target;

import org.springframework.stereotype.Component;
import ro.rentalplatform.chat.domain.ConversationTargetType;
import ro.rentalplatform.common.exception.ForbiddenOperationException;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.rentalrequest.dto.RentalRequestReference;
import ro.rentalplatform.rentalrequest.service.RentalRequestService;
import ro.rentalplatform.user.domain.Role;
import ro.rentalplatform.user.service.UserService;

/** Proprietarul contactează chiriașul care a postat o cerere (CHAT-02). */
@Component
public class RequestConversationTargetResolver implements ConversationTargetResolver {

    private static final String UNAVAILABLE_TITLE = "Cerere indisponibilă";

    private final RentalRequestService requestService;
    private final UserService userService;

    public RequestConversationTargetResolver(RentalRequestService requestService, UserService userService) {
        this.requestService = requestService;
        this.userService = userService;
    }

    @Override
    public boolean supports(ConversationTargetType type) {
        return type == ConversationTargetType.REQUEST;
    }

    @Override
    public ConversationTarget resolveForStart(Long requestId, Long currentUserId) {
        if (!Role.LANDLORD.name().equals(userService.getById(currentUserId).role())) {
            throw new ForbiddenOperationException("Doar proprietarii pot contacta chiriașul unei cereri.");
        }
        RentalRequestReference request = requestService.findReference(requestId)
                .filter(found -> !found.deleted())
                .orElseThrow(() -> new NotFoundException("Cererea nu a fost găsită."));
        return new ConversationTarget(ConversationTargetType.REQUEST, request.id(), request.title(),
                request.active(), request.tenantId(), currentUserId);
    }

    @Override
    public ConversationTarget describe(Long requestId) {
        return requestService.findReference(requestId)
                .map(request -> new ConversationTarget(ConversationTargetType.REQUEST, request.id(),
                        request.title(), request.active(), request.tenantId(), null))
                .orElseGet(() -> new ConversationTarget(ConversationTargetType.REQUEST, requestId,
                        UNAVAILABLE_TITLE, false, null, null));
    }
}
