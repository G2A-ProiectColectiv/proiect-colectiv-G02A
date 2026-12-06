package ro.rentalplatform.notification.listener;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ro.rentalplatform.listing.event.ListingBlockedEvent;
import ro.rentalplatform.listing.event.ListingUnblockedEvent;
import ro.rentalplatform.notification.FrontendLinkBuilder;
import ro.rentalplatform.notification.service.EmailMessage;
import ro.rentalplatform.notification.service.NotificationService;
import ro.rentalplatform.user.domain.UserStatus;
import ro.rentalplatform.user.dto.UserDto;
import ro.rentalplatform.user.service.UserService;

import java.util.HashMap;
import java.util.Map;

/** Trimite proprietarului notificări pe email la blocarea sau deblocarea unui anunț (PADM-10, PADM-11). */
@Component
public class ListingModerationEmailListener {

    private final UserService userService;
    private final NotificationService notificationService;
    private final FrontendLinkBuilder frontendLinkBuilder;

    public ListingModerationEmailListener(UserService userService,
                                          NotificationService notificationService,
                                          FrontendLinkBuilder frontendLinkBuilder) {
        this.userService = userService;
        this.notificationService = notificationService;
        this.frontendLinkBuilder = frontendLinkBuilder;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onListingBlocked(ListingBlockedEvent event) {
        UserDto owner = userService.getById(event.ownerId());
        if (!UserStatus.ACTIVE.name().equals(owner.status())) {
            return;
        }
        Map<String, Object> model = new HashMap<>();
        model.put("firstName", owner.firstName());
        model.put("listingTitle", event.listingTitle());
        model.put("reason", event.reason().getLabel());
        model.put("comment", event.comment() != null ? event.comment() : "");
        model.put("myListingsUrl", frontendLinkBuilder.link("/my-listings"));

        notificationService.send(new EmailMessage(
                owner.email(),
                "Anunțul tău a fost blocat",
                "email/listing-blocked",
                model
        ));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onListingUnblocked(ListingUnblockedEvent event) {
        UserDto owner = userService.getById(event.ownerId());
        if (!UserStatus.ACTIVE.name().equals(owner.status())) {
            return;
        }
        Map<String, Object> model = Map.of(
                "firstName", owner.firstName(),
                "listingTitle", event.listingTitle(),
                "myListingsUrl", frontendLinkBuilder.link("/my-listings")
        );

        notificationService.send(new EmailMessage(
                owner.email(),
                "Anunțul tău a fost reactivat",
                "email/listing-unblocked",
                model
        ));
    }
}
