package ro.rentalplatform.listing.dto;

import ro.rentalplatform.listing.domain.ListingStatus;

import java.util.Set;

public record ModerationListingFilter(
        String title,
        String owner,
        String city,
        ListingStatus status,
        Boolean hasOpenReports,
        Set<Long> openReportTargetIds
) {
    public ModerationListingFilter(String title,
                                   String owner,
                                   String city,
                                   ListingStatus status,
                                   Boolean hasOpenReports) {
        this(title, owner, city, status, hasOpenReports, null);
    }
}
