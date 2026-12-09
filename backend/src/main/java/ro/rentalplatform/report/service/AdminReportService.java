package ro.rentalplatform.report.service;

import org.springframework.data.domain.Pageable;
import ro.rentalplatform.common.dto.PageResponse;
import ro.rentalplatform.report.domain.ReportReason;
import ro.rentalplatform.report.domain.ReportStatus;
import ro.rentalplatform.report.domain.ReportTargetType;
import ro.rentalplatform.report.dto.AdminReportGroupDetailsDto;
import ro.rentalplatform.report.dto.AdminReportGroupDto;
import ro.rentalplatform.report.dto.CloseReportRequest;

public interface AdminReportService {

    PageResponse<AdminReportGroupDto> searchGroups(
            ReportTargetType targetType,
            ReportStatus status,
            ReportReason reason,
            Pageable pageable
    );

    AdminReportGroupDetailsDto getGroupDetails(ReportTargetType targetType, Long targetId);

    void closeReports(ReportTargetType targetType, Long targetId, CloseReportRequest request);
}
