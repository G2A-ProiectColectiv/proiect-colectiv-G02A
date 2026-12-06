package ro.rentalplatform.admin.service;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.admin.dto.AdminUpdateUserRequest;
import ro.rentalplatform.admin.dto.AdminUserDto;
import ro.rentalplatform.admin.dto.AdminUserSearchCriteria;
import ro.rentalplatform.admin.dto.AdminUserSummaryDto;
import ro.rentalplatform.common.dto.PageResponse;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.listing.service.ListingCountService;
import ro.rentalplatform.rentalrequest.service.RentalRequestCountService;
import ro.rentalplatform.security.CurrentUserProvider;
import ro.rentalplatform.user.dto.UserAdminView;
import ro.rentalplatform.user.service.AccountService;
import ro.rentalplatform.user.service.UserDirectoryService;

import java.util.List;
import java.util.Map;

@Service
public class AdminUserServiceImpl implements AdminUserService {

    private final UserDirectoryService userDirectoryService;
    private final ListingCountService listingCountService;
    private final RentalRequestCountService rentalRequestCountService;
    private final AccountService accountService;
    private final CurrentUserProvider currentUserProvider;

    public AdminUserServiceImpl(UserDirectoryService userDirectoryService,
                                ListingCountService listingCountService,
                                RentalRequestCountService rentalRequestCountService,
                                AccountService accountService,
                                CurrentUserProvider currentUserProvider) {
        this.userDirectoryService = userDirectoryService;
        this.listingCountService = listingCountService;
        this.rentalRequestCountService = rentalRequestCountService;
        this.accountService = accountService;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AdminUserSummaryDto> search(AdminUserSearchCriteria criteria, Pageable pageable) {
        String searchText = criteria != null ? criteria.search() : null;
        var role = criteria != null ? criteria.role() : null;

        PageResponse<UserAdminView> page = userDirectoryService.searchUsers(searchText, role, pageable);
        List<Long> userIds = page.items().stream().map(UserAdminView::id).toList();

        Map<Long, Long> listingCounts = listingCountService.countByLandlordIds(userIds);
        Map<Long, Long> requestCounts = rentalRequestCountService.countByTenantIds(userIds);

        List<AdminUserSummaryDto> items = page.items().stream()
                .map(user -> new AdminUserSummaryDto(
                        user.id(),
                        user.email(),
                        user.firstName(),
                        user.lastName(),
                        user.phone(),
                        user.role(),
                        user.avatarUrl(),
                        user.createdAt(),
                        listingCounts.getOrDefault(user.id(), 0L),
                        requestCounts.getOrDefault(user.id(), 0L)
                ))
                .toList();

        return new PageResponse<>(
                items,
                page.page(),
                page.size(),
                page.totalElements(),
                page.totalPages()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AdminUserDto getById(Long id) {
        return toDto(userDirectoryService.getUserForAdmin(id));
    }

    @Override
    @Transactional
    public AdminUserDto update(Long id, AdminUpdateUserRequest request) {
        UserAdminView updated = userDirectoryService.updateUserByAdmin(
                id,
                request.firstName(),
                request.lastName(),
                request.email(),
                request.phone(),
                request.bio()
        );
        return toDto(updated);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Long adminId = currentUserProvider.getCurrentUserId()
                .orElseThrow(() -> new NotFoundException("Utilizatorul nu a fost găsit."));
        accountService.deleteByAdmin(id, adminId);
    }

    private static AdminUserDto toDto(UserAdminView user) {
        return new AdminUserDto(
                user.id(),
                user.email(),
                user.firstName(),
                user.lastName(),
                user.phone(),
                user.bio(),
                user.role(),
                user.avatarUrl(),
                user.createdAt()
        );
    }
}
