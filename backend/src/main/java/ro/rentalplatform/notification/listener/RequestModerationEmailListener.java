package ro.rentalplatform.notification.listener;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ro.rentalplatform.notification.FrontendLinkBuilder;
import ro.rentalplatform.notification.service.EmailMessage;
import ro.rentalplatform.notification.service.NotificationService;
import ro.rentalplatform.rentalrequest.event.RequestBlockedEvent;
import ro.rentalplatform.rentalrequest.event.RequestUnblockedEvent;
import ro.rentalplatform.user.domain.UserStatus;
import ro.rentalplatform.user.dto.UserDto;
import ro.rentalplatform.user.service.UserService;

import java.util.HashMap;
import java.util.Map;

/** Trimite chiriașului notificări pe email la blocarea sau deblocarea unei cereri (PADM-17). */
@Component
public class RequestModerationEmailListener {

    private final UserService userService;
    private final NotificationService notificationService;
    private final FrontendLinkBuilder frontendLinkBuilder;

    public RequestModerationEmailListener(UserService userService,
                                          NotificationService notificationService,
                                          FrontendLinkBuilder frontendLinkBuilder) {
        this.userService = userService;
        this.notificationService = notificationService;
        this.frontendLinkBuilder = frontendLinkBuilder;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onRequestBlocked(RequestBlockedEvent event) {
        UserDto tenant = userService.getById(event.tenantId());
        if (!UserStatus.ACTIVE.name().equals(tenant.status())) {
            return;
        }
        Map<String, Object> model = new HashMap<>();
        model.put("firstName", tenant.firstName());
        model.put("requestTitle", event.requestTitle());
        model.put("reason", event.reason().getLabel());
        model.put("comment", event.comment() != null ? event.comment() : "");
        model.put("myRequestsUrl", frontendLinkBuilder.link("/my-requests"));

        notificationService.send(new EmailMessage(
                tenant.email(),
                "Cererea ta a fost blocată",
                "email/request-blocked",
                model
        ));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onRequestUnblocked(RequestUnblockedEvent event) {
        UserDto tenant = userService.getById(event.tenantId());
        if (!UserStatus.ACTIVE.name().equals(tenant.status())) {
            return;
        }
        Map<String, Object> model = Map.of(
                "firstName", tenant.firstName(),
                "requestTitle", event.requestTitle(),
                "myRequestsUrl", frontendLinkBuilder.link("/my-requests")
        );

        notificationService.send(new EmailMessage(
                tenant.email(),
                "Cererea ta a fost reactivată",
                "email/request-unblocked",
                model
        ));
    }
}
