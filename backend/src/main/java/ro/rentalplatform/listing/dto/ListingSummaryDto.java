package ro.rentalplatform.listing.dto;

import ro.rentalplatform.common.domain.BlockReason;
import ro.rentalplatform.listing.domain.Currency;
import ro.rentalplatform.listing.domain.ListingStatus;
import ro.rentalplatform.listing.domain.PropertyType;
import ro.rentalplatform.verification.dto.VerificationBadgeDto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record ListingSummaryDto(
        Long id,
        String title,
        BigDecimal price,
        Currency currency,
        ListingStatus status,
        String primaryImage,
        Instant createdAt,
        PropertyType type,
        Short rooms,
        Short bathrooms,
        BigDecimal areaSqm,
        String city,
        LocalDate availableFrom,
        Boolean blocked,
        BlockReason blockReason,
        String blockComment,
        Boolean verified,
        VerificationBadgeDto verification
) {

    public ListingSummaryDto withVerification(Boolean verified, VerificationBadgeDto verification) {
        return new ListingSummaryDto(
                id, title, price, currency, status, primaryImage, createdAt,
                type, rooms, bathrooms, areaSqm, city, availableFrom,
                blocked, blockReason, blockComment, verified, verification
        );
    }
}
