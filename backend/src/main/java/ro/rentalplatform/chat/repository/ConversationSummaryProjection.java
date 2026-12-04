package ro.rentalplatform.chat.repository;

import java.time.Instant;

/** Rezultatul listei de conversații: ultimul mesaj și numărul de necitite vin din aceeași interogare. */
public interface ConversationSummaryProjection {

    Long getId();

    Long getTenantId();

    Long getLandlordId();

    Long getListingId();

    Long getRequestId();

    Instant getLastMessageAt();

    String getLastMessageBody();

    Long getLastMessageSenderId();

    Instant getLastMessageCreatedAt();

    long getUnreadCount();
}
