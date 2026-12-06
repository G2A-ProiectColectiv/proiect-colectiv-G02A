package ro.rentalplatform.listing.dto;

import ro.rentalplatform.listing.domain.ListingStatus;

public record ModerationListingFilter(
        String title,
        String owner,
        String city,
        ListingStatus status,
        Boolean hasOpenReports
) {
}
