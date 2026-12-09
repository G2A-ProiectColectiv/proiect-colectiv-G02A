package ro.rentalplatform.report.dto;

import ro.rentalplatform.report.domain.ReportTargetType;

import java.util.List;

/** Detaliile grupului de rapoarte pentru un element raportat (RAP-08). */
public record AdminReportGroupDetailsDto(
        ReportTargetType targetType,
        Long targetId,
        ReportedItemDto target,
        List<ReportItemDto> reports
) {

    public record ReportedItemDto(
            Long id,
            String title,
            String status
    ) {
    }
}
