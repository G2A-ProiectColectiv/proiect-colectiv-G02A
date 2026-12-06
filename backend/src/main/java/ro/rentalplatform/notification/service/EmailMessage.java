package ro.rentalplatform.notification.service;

import java.util.Map;

/** Mesaj pregătit pentru randare și trimitere asincronă prin {@link NotificationService}. */
public record EmailMessage(
        String to,
        String subject,
        String template,
        Map<String, Object> model
) {

    public EmailMessage {
        model = model == null ? Map.of() : Map.copyOf(model);
    }
}
