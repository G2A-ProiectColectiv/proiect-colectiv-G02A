package ro.rentalplatform.rentalrequest.dto;

import ro.rentalplatform.rentalrequest.domain.RequestStatus;

public record ModerationRequestFilter(
        String title,
        String owner,
        String city,
        RequestStatus status,
        Boolean hasOpenReports
) {
}
