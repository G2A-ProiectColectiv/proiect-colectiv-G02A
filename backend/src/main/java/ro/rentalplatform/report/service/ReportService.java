package ro.rentalplatform.report.service;

import ro.rentalplatform.report.dto.CreateReportRequest;

public interface ReportService {

    void create(CreateReportRequest request);
}
