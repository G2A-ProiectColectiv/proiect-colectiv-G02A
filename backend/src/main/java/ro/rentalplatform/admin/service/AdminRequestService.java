package ro.rentalplatform.admin.service;

import org.springframework.data.domain.Pageable;
import ro.rentalplatform.admin.dto.AdminRequestDetailsDto;
import ro.rentalplatform.admin.dto.AdminRequestSearchCriteria;
import ro.rentalplatform.admin.dto.AdminRequestSummaryDto;
import ro.rentalplatform.admin.dto.BlockContentRequest;
import ro.rentalplatform.admin.dto.DeleteContentRequest;
import ro.rentalplatform.common.dto.PageResponse;

public interface AdminRequestService {

    PageResponse<AdminRequestSummaryDto> search(AdminRequestSearchCriteria criteria, Pageable pageable);

    AdminRequestDetailsDto getById(Long id);

    void block(Long id, BlockContentRequest request);

    void unblock(Long id);

    void delete(Long id, DeleteContentRequest request);
}
