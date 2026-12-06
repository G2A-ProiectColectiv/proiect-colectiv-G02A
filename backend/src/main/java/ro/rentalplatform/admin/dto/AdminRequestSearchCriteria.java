package ro.rentalplatform.admin.dto;

import ro.rentalplatform.rentalrequest.domain.RequestStatus;

public record AdminRequestSearchCriteria(
        String title,
        String owner,
        String city,
        RequestStatus status,
        Boolean hasOpenReports
) {
}
