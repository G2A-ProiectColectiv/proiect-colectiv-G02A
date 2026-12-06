package ro.rentalplatform.notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import ro.rentalplatform.notification.EmailService;
import ro.rentalplatform.notification.config.NotificationProperties;

/**
 * Trimite emailurile în fundal, pe executorul {@code mailExecutor}, cu până la {@code mailRetryMax} reîncercări
 * și pauze exponențiale crescătoare (NF-30). Eșecul final intră în log fără a bloca cererea HTTP.
 */
@Slf4j
@Component
public class AsyncEmailSender {

    private final EmailService emailService;
    private final NotificationProperties properties;

    public AsyncEmailSender(EmailService emailService, NotificationProperties properties) {
        this.emailService = emailService;
        this.properties = properties;
    }

    @Async("mailExecutor")
    public void sendAsync(EmailMessage message) {
        int maxRetries = Math.max(0, properties.getMailRetryMax());
        long baseBackoffMs = Math.max(0L, properties.getMailBackoffMs());

        for (int attempt = 0; attempt <= maxRetries; attempt++) {
            try {
                emailService.send(message.to(), message.subject(), message.template(), message.model());
                return;
            } catch (RuntimeException ex) {
                if (attempt == maxRetries) {
                    log.error("Trimiterea emailului către {} (subiect: {}) a eșuat după {} încercări.",
                            message.to(), message.subject(), attempt + 1, ex);
                    return;
                }
                long delayMs = baseBackoffMs * (1L << Math.min(attempt, 30));
                log.warn("Încercarea {} de trimitere email către {} a eșuat; reîncercăm în {} ms.",
                        attempt + 1, message.to(), delayMs, ex);
                if (delayMs > 0L && !sleepQuietly(delayMs)) {
                    log.error("Reîncercarea trimiterii emailului către {} a fost întreruptă.", message.to());
                    return;
                }
            }
        }
    }

    private boolean sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
            return true;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
