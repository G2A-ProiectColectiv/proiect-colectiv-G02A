package ro.rentalplatform.chat.target;

import org.springframework.stereotype.Component;
import ro.rentalplatform.chat.domain.ConversationTargetType;
import ro.rentalplatform.common.exception.ForbiddenOperationException;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.listing.dto.ListingReference;
import ro.rentalplatform.listing.service.ListingService;
import ro.rentalplatform.user.domain.Role;
import ro.rentalplatform.user.service.UserService;

/** Chiriașul contactează proprietarul unui anunț (CHAT-01). */
@Component
public class ListingConversationTargetResolver implements ConversationTargetResolver {

    private static final String UNAVAILABLE_TITLE = "Anunț indisponibil";

    private final ListingService listingService;
    private final UserService userService;

    public ListingConversationTargetResolver(ListingService listingService, UserService userService) {
        this.listingService = listingService;
        this.userService = userService;
    }

    @Override
    public boolean supports(ConversationTargetType type) {
        return type == ConversationTargetType.LISTING;
    }

    @Override
    public ConversationTarget resolveForStart(Long listingId, Long currentUserId) {
        if (!Role.TENANT.name().equals(userService.getById(currentUserId).role())) {
            throw new ForbiddenOperationException("Doar chiriașii pot contacta proprietarul unui anunț.");
        }
        ListingReference listing = listingService.findReference(listingId)
                .filter(found -> !found.deleted())
                .orElseThrow(() -> new NotFoundException("Anunțul nu a fost găsit."));
        return new ConversationTarget(ConversationTargetType.LISTING, listing.id(), listing.title(),
                listing.active(), currentUserId, listing.landlordId());
    }

    @Override
    public ConversationTarget describe(Long listingId) {
        return listingService.findReference(listingId)
                .map(listing -> new ConversationTarget(ConversationTargetType.LISTING, listing.id(),
                        listing.title(), listing.active(), null, listing.landlordId()))
                .orElseGet(() -> new ConversationTarget(ConversationTargetType.LISTING, listingId,
                        UNAVAILABLE_TITLE, false, null, null));
    }
}
