package ro.rentalplatform.report.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ro.rentalplatform.report.domain.ReportReason;
import ro.rentalplatform.report.domain.ReportTargetType;

/** Corpul cererii {@code POST /api/reports} (RAP-01, RAP-02). */
public record CreateReportRequest(
        @NotNull(message = "Tipul elementului raportat este obligatoriu.")
        ReportTargetType targetType,

        @NotNull(message = "Identificatorul elementului raportat este obligatoriu.")
        Long targetId,

        @NotNull(message = "Motivul raportării este obligatoriu.")
        ReportReason reason,

        @Size(max = 500, message = "Comentariul poate avea maximum 500 de caractere.")
        String comment
) {
}
