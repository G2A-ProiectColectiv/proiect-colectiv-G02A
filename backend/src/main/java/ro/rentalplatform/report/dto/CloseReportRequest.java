package ro.rentalplatform.report.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ro.rentalplatform.report.domain.ReportStatus;

/** Corpul cererii {@code POST /api/admin/reports/{targetType}/{targetId}/close} (RAP-09). */
public record CloseReportRequest(
        @NotNull(message = "Statusul de închidere este obligatoriu.")
        ReportStatus status,

        @Size(max = 500, message = "Nota administratorului poate avea maximum 500 de caractere.")
        String adminNote
) {
}
