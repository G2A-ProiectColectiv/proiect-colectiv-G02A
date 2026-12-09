package ro.rentalplatform.verification;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ro.rentalplatform.security.CorsConfig;
import ro.rentalplatform.security.CurrentUserProvider;
import ro.rentalplatform.security.JwtService;
import ro.rentalplatform.security.RestAccessDeniedHandler;
import ro.rentalplatform.security.RestAuthenticationEntryPoint;
import ro.rentalplatform.security.SecurityConfig;
import ro.rentalplatform.storage.privatefile.PrivateDocumentStorage;
import ro.rentalplatform.user.repository.UserRepository;
import ro.rentalplatform.verification.controller.AdminVerificationController;
import ro.rentalplatform.verification.domain.AuditAction;
import ro.rentalplatform.verification.domain.DocumentKind;
import ro.rentalplatform.verification.domain.VerificationDocument;
import ro.rentalplatform.verification.repository.VerificationDocumentRepository;
import ro.rentalplatform.verification.service.VerificationAuditLogger;
import ro.rentalplatform.verification.service.VerificationDecisionService;
import ro.rentalplatform.verification.service.VerificationDocumentAccessService;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminVerificationController.class)
@Import({SecurityConfig.class, RestAuthenticationEntryPoint.class,
        RestAccessDeniedHandler.class, CorsConfig.class})
class AdminVerificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VerificationDecisionService decisionService;
    @MockitoBean
    private VerificationDocumentAccessService documentAccessService;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UserRepository userRepository;

    @Test
    void unauthenticatedCannotAccessVerificationDocuments() throws Exception {
        mockMvc.perform(get("/api/admin/verifications/5/documents/9"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "LANDLORD")
    void nonAdminCannotAccessVerificationDocuments() throws Exception {
        mockMvc.perform(get("/api/admin/verifications/5/documents/9"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanStreamDocumentWithNoStoreAndNoSniffHeaders() throws Exception {
        byte[] content = new byte[] {1, 2, 3, 4};
        when(documentAccessService.loadForAdmin(5L, 9L))
                .thenReturn(new VerificationDocumentAccessService.DocumentPayload(content, "image/jpeg"));

        mockMvc.perform(get("/api/admin/verifications/5/documents/9"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(content().contentType("image/jpeg"))
                .andExpect(content().bytes(content));
    }

    @Test
    void documentAccessServiceLogsAuditEntryOnEveryRead() {
        VerificationDocumentRepository docRepo = mock(VerificationDocumentRepository.class);
        PrivateDocumentStorage storage = mock(PrivateDocumentStorage.class);
        VerificationAuditLogger auditLogger = mock(VerificationAuditLogger.class);
        CurrentUserProvider userProvider = mock(CurrentUserProvider.class);

        VerificationDocument doc = VerificationDocument.builder()
                .id(9L)
                .requestId(5L)
                .kind(DocumentKind.ID_FRONT)
                .contentType("application/pdf")
                .storageRef("ref.enc")
                .expiresAt(Instant.now())
                .build();
        when(docRepo.findByIdAndRequestId(9L, 5L)).thenReturn(Optional.of(doc));
        when(storage.load("ref.enc")).thenReturn(new byte[] {9, 8});
        when(userProvider.getCurrentUserId()).thenReturn(Optional.of(1L));

        VerificationDocumentAccessService accessService = new VerificationDocumentAccessService(
                docRepo, storage, auditLogger, userProvider
        );
        VerificationDocumentAccessService.DocumentPayload payload = accessService.loadForAdmin(5L, 9L);

        assertArrayEquals(new byte[] {9, 8}, payload.content());
        verify(auditLogger).log(5L, 1L, AuditAction.DOCUMENT_VIEWED);
    }
}
