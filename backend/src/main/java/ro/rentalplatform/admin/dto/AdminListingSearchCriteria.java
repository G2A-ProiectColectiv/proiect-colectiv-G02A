package ro.rentalplatform.admin.dto;

import ro.rentalplatform.listing.domain.ListingStatus;

public record AdminListingSearchCriteria(
        String title,
        String owner,
        String city,
        ListingStatus status,
        Boolean hasOpenReports
) {
}
