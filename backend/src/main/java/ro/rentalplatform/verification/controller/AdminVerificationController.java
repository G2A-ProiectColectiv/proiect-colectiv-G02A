package ro.rentalplatform.verification.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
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
import ro.rentalplatform.verification.domain.VerificationStatus;
import ro.rentalplatform.verification.domain.VerificationType;
import ro.rentalplatform.verification.dto.AdminVerificationDetailsDto;
import ro.rentalplatform.verification.dto.AdminVerificationSummaryDto;
import ro.rentalplatform.verification.dto.ApproveVerificationRequest;
import ro.rentalplatform.verification.dto.RejectVerificationRequest;
import ro.rentalplatform.verification.dto.RevokeVerificationRequest;
import ro.rentalplatform.verification.service.VerificationDecisionService;
import ro.rentalplatform.verification.service.VerificationDocumentAccessService;

@RestController
@RequestMapping("/api/admin/verifications")
@PreAuthorize("hasRole('ADMIN')")
public class AdminVerificationController {

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private final VerificationDecisionService decisionService;
    private final VerificationDocumentAccessService documentAccessService;

    public AdminVerificationController(VerificationDecisionService decisionService,
                                       VerificationDocumentAccessService documentAccessService) {
        this.decisionService = decisionService;
        this.documentAccessService = documentAccessService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<AdminVerificationSummaryDto>> search(
            @RequestParam(required = false) VerificationType type,
            @RequestParam(required = false) VerificationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size
    ) {
        Pageable pageable = PageRequest.of(
                Math.max(0, page),
                Math.min(Math.max(1, size), MAX_PAGE_SIZE)
        );
        return ResponseEntity.ok(decisionService.search(type, status, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminVerificationDetailsDto> getDetails(@PathVariable Long id) {
        return ResponseEntity.ok(decisionService.getDetails(id));
    }

    @GetMapping("/{id}/documents/{docId}")
    public ResponseEntity<byte[]> getDocument(@PathVariable Long id, @PathVariable Long docId) {
        VerificationDocumentAccessService.DocumentPayload payload =
                documentAccessService.loadForAdmin(id, docId);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header("X-Content-Type-Options", "nosniff")
                .contentType(MediaType.parseMediaType(payload.contentType()))
                .body(payload.content());
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<Void> approve(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) ApproveVerificationRequest request
    ) {
        decisionService.approve(id, request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<Void> reject(
            @PathVariable Long id,
            @Valid @RequestBody RejectVerificationRequest request
    ) {
        decisionService.reject(id, request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/revoke")
    public ResponseEntity<Void> revoke(
            @PathVariable Long id,
            @Valid @RequestBody RevokeVerificationRequest request
    ) {
        decisionService.revoke(id, request);
        return ResponseEntity.noContent().build();
    }
}
