package ro.rentalplatform.notification.listener;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ro.rentalplatform.notification.service.EmailMessage;
import ro.rentalplatform.notification.service.NotificationService;
import ro.rentalplatform.report.domain.ReportTargetType;
import ro.rentalplatform.report.event.ReportClosedEvent;
import ro.rentalplatform.user.domain.UserStatus;
import ro.rentalplatform.user.dto.UserDto;
import ro.rentalplatform.user.service.UserService;

import java.util.Map;

/** Trimite celui care a raportat rezultatul analizării raportului, fără detalii despre proprietar (RAP-12). */
@Component
public class ReportOutcomeEmailListener {

    private final UserService userService;
    private final NotificationService notificationService;

    public ReportOutcomeEmailListener(UserService userService, NotificationService notificationService) {
        this.userService = userService;
        this.notificationService = notificationService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onReportClosed(ReportClosedEvent event) {
        if (event.reporterId() == null) {
            return;
        }
        UserDto reporter = userService.getById(event.reporterId());
        if (!UserStatus.ACTIVE.name().equals(reporter.status())) {
            return;
        }

        String targetLabel = event.targetType() == ReportTargetType.LISTING ? "anunțul" : "cererea";
        Map<String, Object> model = Map.of(
                "firstName", reporter.firstName(),
                "targetLabel", targetLabel
        );

        if (event.outcome() == ReportClosedEvent.Outcome.ACTION_TAKEN) {
            notificationService.send(new EmailMessage(
                    reporter.email(),
                    "Raportul tău a fost analizat",
                    "email/report-action-taken",
                    model
            ));
        } else {
            notificationService.send(new EmailMessage(
                    reporter.email(),
                    "Raportul tău a fost analizat",
                    "email/report-no-issue",
                    model
            ));
        }
    }
}
