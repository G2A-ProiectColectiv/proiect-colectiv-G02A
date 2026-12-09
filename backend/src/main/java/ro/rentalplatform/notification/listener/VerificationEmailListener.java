package ro.rentalplatform.notification.listener;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ro.rentalplatform.notification.FrontendLinkBuilder;
import ro.rentalplatform.notification.service.EmailMessage;
import ro.rentalplatform.notification.service.NotificationService;
import ro.rentalplatform.user.domain.UserStatus;
import ro.rentalplatform.user.dto.UserDto;
import ro.rentalplatform.user.service.UserService;
import ro.rentalplatform.verification.domain.VerificationType;
import ro.rentalplatform.verification.event.VerificationDecidedEvent;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/** Trimite proprietarului notificări pe email la decizii și expirări de verificare (VER-11, VER-14). */
@Component
public class VerificationEmailListener {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy").withZone(ZoneId.of("Europe/Bucharest"));

    private final UserService userService;
    private final NotificationService notificationService;
    private final FrontendLinkBuilder frontendLinkBuilder;

    public VerificationEmailListener(UserService userService,
                                     NotificationService notificationService,
                                     FrontendLinkBuilder frontendLinkBuilder) {
        this.userService = userService;
        this.notificationService = notificationService;
        this.frontendLinkBuilder = frontendLinkBuilder;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onVerificationDecided(VerificationDecidedEvent event) {
        if (event.userId() == null) {
            return;
        }
        UserDto user = userService.getById(event.userId());
        if (!UserStatus.ACTIVE.name().equals(user.status())) {
            return;
        }

        String verificationLabel = event.type() == VerificationType.IDENTITY
                ? "verificarea identității"
                : "verificarea proprietății";
        String verificationUrl = frontendLinkBuilder.link("/profile/verification");

        Map<String, Object> model = new HashMap<>();
        model.put("firstName", user.firstName());
        model.put("verificationLabel", verificationLabel);
        model.put("verificationUrl", verificationUrl);
        model.put("expiresAt", event.expiresAt() != null ? DATE_FORMATTER.format(event.expiresAt()) : "");
        model.put("reason", event.rejectionReason() != null ? event.rejectionReason().getLabel() : "");
        model.put("comment", event.comment() != null ? event.comment() : "");

        switch (event.decision()) {
            case APPROVED -> notificationService.send(new EmailMessage(
                    user.email(),
                    "Verificare aprobată",
                    "email/verification-approved",
                    model
            ));
            case REJECTED -> notificationService.send(new EmailMessage(
                    user.email(),
                    "Verificare respinsă",
                    "email/verification-rejected",
                    model
            ));
            case REVOKED, AUTO_REVOKED, EXPIRED -> notificationService.send(new EmailMessage(
                    user.email(),
                    "Verificarea a fost retrasă",
                    "email/verification-revoked",
                    model
            ));
            case EXPIRING_SOON -> notificationService.send(new EmailMessage(
                    user.email(),
                    "Verificarea ta expiră în curând",
                    "email/verification-expiring",
                    model
            ));
        }
    }
}
