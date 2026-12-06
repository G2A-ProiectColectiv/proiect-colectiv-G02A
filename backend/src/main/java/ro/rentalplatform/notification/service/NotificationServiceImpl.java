package ro.rentalplatform.notification.service;

import org.springframework.stereotype.Service;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final EmailTemplateRenderer templateRenderer;
    private final AsyncEmailSender asyncEmailSender;

    public NotificationServiceImpl(EmailTemplateRenderer templateRenderer, AsyncEmailSender asyncEmailSender) {
        this.templateRenderer = templateRenderer;
        this.asyncEmailSender = asyncEmailSender;
    }

    @Override
    public void send(EmailMessage message) {
        templateRenderer.render(message.template(), message.model());
        asyncEmailSender.sendAsync(message);
    }
}
