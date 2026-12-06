package ro.rentalplatform.admin.dto;

import ro.rentalplatform.common.domain.BlockReason;
import ro.rentalplatform.listing.domain.Amenity;
import ro.rentalplatform.listing.domain.Currency;
import ro.rentalplatform.listing.domain.ListingStatus;
import ro.rentalplatform.listing.domain.PropertyType;
import ro.rentalplatform.listing.dto.ListingImageDto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record AdminListingDetailsDto(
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
        BlockReason blockReason,
        String blockComment,
        Instant blockedAt
) {

    public record Owner(
            Long id,
            String firstName,
            String lastName,
            String avatarUrl,
            String phone,
            String email
    ) {
    }
}
