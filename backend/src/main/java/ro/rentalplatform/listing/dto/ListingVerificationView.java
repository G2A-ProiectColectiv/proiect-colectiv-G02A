package ro.rentalplatform.listing.dto;

import ro.rentalplatform.listing.domain.ListingStatus;
import ro.rentalplatform.listing.domain.PropertyType;

import java.time.Instant;

/** Date minimale ale unui anunț necesare modulului de verificare (VER-07, VER-09). */
public record ListingVerificationView(
        Long id,
        Long landlordId,
        String title,
        String address,
        String city,
        PropertyType propertyType,
        ListingStatus status,
        Instant propertyVerifiedAt,
        String cadastralNumber,
        boolean landlordIdentityVerified
) {
}
