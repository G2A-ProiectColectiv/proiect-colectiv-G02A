package ro.rentalplatform.alert.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record AlertDeliveryId(
        @Column(name = "saved_search_id") Long savedSearchId,
        @Column(name = "listing_id") Long listingId
) implements Serializable {
}
