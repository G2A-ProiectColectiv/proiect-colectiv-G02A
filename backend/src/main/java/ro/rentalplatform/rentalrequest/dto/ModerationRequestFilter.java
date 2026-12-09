package ro.rentalplatform.rentalrequest.dto;

import ro.rentalplatform.rentalrequest.domain.RequestStatus;

import java.util.Set;

public record ModerationRequestFilter(
        String title,
        String owner,
        String city,
        RequestStatus status,
        Boolean hasOpenReports,
        Set<Long> openReportTargetIds
) {
    public ModerationRequestFilter(String title,
                                   String owner,
                                   String city,
                                   RequestStatus status,
                                   Boolean hasOpenReports) {
        this(title, owner, city, status, hasOpenReports, null);
    }
}
