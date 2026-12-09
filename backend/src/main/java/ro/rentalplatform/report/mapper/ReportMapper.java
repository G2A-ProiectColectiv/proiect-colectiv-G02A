package ro.rentalplatform.report.mapper;

import org.springframework.stereotype.Component;
import ro.rentalplatform.report.domain.Report;
import ro.rentalplatform.report.dto.ReportItemDto;

@Component
public class ReportMapper {

    public ReportItemDto toItemDto(Report report) {
        return new ReportItemDto(
                report.getReason(),
                report.getComment(),
                report.getCreatedAt(),
                report.getStatus()
        );
    }
}
