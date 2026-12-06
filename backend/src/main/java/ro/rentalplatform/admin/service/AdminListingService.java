package ro.rentalplatform.admin.service;

import org.springframework.data.domain.Pageable;
import ro.rentalplatform.admin.dto.AdminListingDetailsDto;
import ro.rentalplatform.admin.dto.AdminListingSearchCriteria;
import ro.rentalplatform.admin.dto.AdminListingSummaryDto;
import ro.rentalplatform.admin.dto.BlockContentRequest;
import ro.rentalplatform.admin.dto.DeleteContentRequest;
import ro.rentalplatform.common.dto.PageResponse;

public interface AdminListingService {

    PageResponse<AdminListingSummaryDto> search(AdminListingSearchCriteria criteria, Pageable pageable);

    AdminListingDetailsDto getById(Long id);

    void block(Long id, BlockContentRequest request);

    void unblock(Long id);

    void delete(Long id, DeleteContentRequest request);
}
