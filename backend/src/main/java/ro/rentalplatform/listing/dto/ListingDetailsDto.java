package ro.rentalplatform.listing.dto;

import ro.rentalplatform.listing.domain.Amenity;
import ro.rentalplatform.listing.domain.Currency;
import ro.rentalplatform.listing.domain.ListingStatus;
import ro.rentalplatform.listing.domain.PropertyType;
import ro.rentalplatform.verification.dto.VerificationBadgeDto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Pagina publică a unui anunț (DET-01): tot anunțul, pozele și proprietarul.
 * Telefonul proprietarului este {@code null} pentru vizitatorii neautentificați (DET-03).
 */
public record ListingDetailsDto(
        Long id,
        String title,
        String description,
        PropertyType type,
        BigDecimal price,
        Currency currency,
        Short rooms,
        Short bathrooms,
        BigDecimal areaSqm,
        String address,
        String city,
        List<Amenity> amenities,
        LocalDate availableFrom,
        String googleMapsUrl,
        Double latitude,
        Double longitude,
        ListingStatus status,
        List<ListingImageDto> images,
        Owner owner,
        Instant createdAt,
        Instant updatedAt,
        VerificationBadgeDto verification
) {

    public ListingDetailsDto withVerification(boolean ownerIdentityVerified, VerificationBadgeDto verification) {
        return new ListingDetailsDto(
                id, title, description, type, price, currency, rooms, bathrooms, areaSqm,
                address, city, amenities, availableFrom, googleMapsUrl, latitude, longitude,
                status, images, owner.withIdentityVerified(ownerIdentityVerified),
                createdAt, updatedAt, verification
        );
    }

    /** Datele publice ale proprietarului. {@code phone} apare doar pentru utilizatorii autentificați. */
    public record Owner(
            Long id,
            String firstName,
            String lastName,
            String avatarUrl,
            String phone,
            boolean identityVerified
    ) {
        public Owner withIdentityVerified(boolean verified) {
            return new Owner(id, firstName, lastName, avatarUrl, phone, verified);
        }
    }
}
