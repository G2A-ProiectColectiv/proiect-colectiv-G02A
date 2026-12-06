package ro.rentalplatform.notification.service;

/** Punct unic de trimitere a emailurilor aplicației, în fundal și cu reîncercări (NF-30). */
public interface NotificationService {

    void send(EmailMessage message);
}
