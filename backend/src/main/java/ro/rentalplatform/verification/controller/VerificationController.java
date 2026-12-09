package ro.rentalplatform.verification.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ro.rentalplatform.verification.dto.MyVerificationDto;
import ro.rentalplatform.verification.service.VerificationRequestService;

@RestController
@RequestMapping("/api/verifications")
@PreAuthorize("hasRole('LANDLORD')")
public class VerificationController {

    private final VerificationRequestService verificationRequestService;

    public VerificationController(VerificationRequestService verificationRequestService) {
        this.verificationRequestService = verificationRequestService;
    }

    @GetMapping("/me")
    public ResponseEntity<MyVerificationDto> getMyVerification() {
        return ResponseEntity.ok(verificationRequestService.getMyVerification());
    }

    @PostMapping(value = "/identity", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> submitIdentity(
            @RequestPart("idFront") MultipartFile idFront,
            @RequestPart("idBack") MultipartFile idBack,
            @RequestParam("consent") boolean consent
    ) {
        verificationRequestService.submitIdentity(idFront, idBack, consent);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping(value = "/listings/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> submitProperty(
            @PathVariable Long id,
            @RequestPart("landRegistry") MultipartFile landRegistry
    ) {
        verificationRequestService.submitProperty(id, landRegistry);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{id}/documents")
    public ResponseEntity<Void> deleteDocuments(@PathVariable Long id) {
        verificationRequestService.deleteOwnDocuments(id);
        return ResponseEntity.noContent().build();
    }
}
