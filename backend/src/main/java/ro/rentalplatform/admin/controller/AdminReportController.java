package ro.rentalplatform.admin.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ro.rentalplatform.common.dto.PageResponse;
import ro.rentalplatform.report.domain.ReportReason;
import ro.rentalplatform.report.domain.ReportStatus;
import ro.rentalplatform.report.domain.ReportTargetType;
import ro.rentalplatform.report.dto.AdminReportGroupDetailsDto;
import ro.rentalplatform.report.dto.AdminReportGroupDto;
import ro.rentalplatform.report.dto.CloseReportRequest;
import ro.rentalplatform.report.service.AdminReportService;

@RestController
@RequestMapping("/api/admin/reports")
@PreAuthorize("hasRole('ADMIN')")
public class AdminReportController {

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private final AdminReportService adminReportService;

    public AdminReportController(AdminReportService adminReportService) {
        this.adminReportService = adminReportService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<AdminReportGroupDto>> search(
            @RequestParam(required = false) ReportTargetType targetType,
            @RequestParam(required = false) ReportStatus status,
            @RequestParam(required = false) ReportReason reason,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size
    ) {
        Pageable pageable = PageRequest.of(
                Math.max(0, page),
                Math.min(Math.max(1, size), MAX_PAGE_SIZE)
        );
        return ResponseEntity.ok(adminReportService.searchGroups(targetType, status, reason, pageable));
    }

    @GetMapping("/{targetType}/{targetId}")
    public ResponseEntity<AdminReportGroupDetailsDto> getGroupDetails(
            @PathVariable ReportTargetType targetType,
            @PathVariable Long targetId
    ) {
        return ResponseEntity.ok(adminReportService.getGroupDetails(targetType, targetId));
    }

    @PostMapping("/{targetType}/{targetId}/close")
    public ResponseEntity<Void> closeReports(
            @PathVariable ReportTargetType targetType,
            @PathVariable Long targetId,
            @Valid @RequestBody CloseReportRequest request
    ) {
        adminReportService.closeReports(targetType, targetId, request);
        return ResponseEntity.noContent().build();
    }
}
