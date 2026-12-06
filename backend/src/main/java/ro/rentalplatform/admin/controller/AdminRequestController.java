package ro.rentalplatform.admin.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ro.rentalplatform.admin.dto.AdminRequestDetailsDto;
import ro.rentalplatform.admin.dto.AdminRequestSearchCriteria;
import ro.rentalplatform.admin.dto.AdminRequestSummaryDto;
import ro.rentalplatform.admin.dto.BlockContentRequest;
import ro.rentalplatform.admin.dto.DeleteContentRequest;
import ro.rentalplatform.admin.service.AdminRequestService;
import ro.rentalplatform.common.dto.PageResponse;
import ro.rentalplatform.common.web.SortParser;

import java.util.Set;

@RestController
@RequestMapping("/api/admin/requests")
@PreAuthorize("hasRole('ADMIN')")
public class AdminRequestController {

    private static final Set<String> SORT_FIELDS = Set.of("createdAt", "title", "budgetMax");
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.DESC, "createdAt");
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private final AdminRequestService adminRequestService;

    public AdminRequestController(AdminRequestService adminRequestService) {
        this.adminRequestService = adminRequestService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<AdminRequestSummaryDto>> search(
            @ModelAttribute AdminRequestSearchCriteria criteria,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size
    ) {
        Sort parsedSort = SortParser.parse(sort, SORT_FIELDS, DEFAULT_SORT);
        Pageable pageable = PageRequest.of(
                Math.max(0, page),
                Math.min(Math.max(1, size), MAX_PAGE_SIZE),
                parsedSort
        );
        return ResponseEntity.ok(adminRequestService.search(criteria, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminRequestDetailsDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(adminRequestService.getById(id));
    }

    @PostMapping("/{id}/block")
    public ResponseEntity<Void> block(@PathVariable Long id,
                                      @Valid @RequestBody BlockContentRequest request) {
        adminRequestService.block(id, request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/unblock")
    public ResponseEntity<Void> unblock(@PathVariable Long id) {
        adminRequestService.unblock(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       @Valid @RequestBody DeleteContentRequest request) {
        adminRequestService.delete(id, request);
        return ResponseEntity.noContent().build();
    }
}
