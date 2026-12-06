package ro.rentalplatform.admin.service;

import org.springframework.data.domain.Pageable;
import ro.rentalplatform.admin.dto.AdminUpdateUserRequest;
import ro.rentalplatform.admin.dto.AdminUserDto;
import ro.rentalplatform.admin.dto.AdminUserSearchCriteria;
import ro.rentalplatform.admin.dto.AdminUserSummaryDto;
import ro.rentalplatform.common.dto.PageResponse;

public interface AdminUserService {

    PageResponse<AdminUserSummaryDto> search(AdminUserSearchCriteria criteria, Pageable pageable);

    AdminUserDto getById(Long id);

    AdminUserDto update(Long id, AdminUpdateUserRequest request);

    void delete(Long id);
}
