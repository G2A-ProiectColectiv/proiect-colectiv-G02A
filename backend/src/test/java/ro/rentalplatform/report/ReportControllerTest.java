package ro.rentalplatform.report;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ro.rentalplatform.report.controller.ReportController;
import ro.rentalplatform.report.service.ReportService;
import ro.rentalplatform.security.CorsConfig;
import ro.rentalplatform.security.JwtService;
import ro.rentalplatform.security.RestAccessDeniedHandler;
import ro.rentalplatform.security.RestAuthenticationEntryPoint;
import ro.rentalplatform.security.SecurityConfig;
import ro.rentalplatform.user.repository.UserRepository;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReportController.class)
@Import({SecurityConfig.class, RestAuthenticationEntryPoint.class,
        RestAccessDeniedHandler.class, CorsConfig.class})
class ReportControllerTest {

    private static final String VALID_BODY = """
            {
              "targetType": "LISTING",
              "targetId": 10,
              "reason": "FAKE_OR_MISLEADING",
              "comment": "Prețul nu corespunde."
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReportService reportService;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UserRepository userRepository;

    @Test
    void unauthenticatedReturns401() throws Exception {
        mockMvc.perform(post("/api/reports").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCannotSubmitReportReturns403() throws Exception {
        mockMvc.perform(post("/api/reports").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isForbidden());
        verify(reportService, never()).create(any());
    }

    @Test
    @WithMockUser(roles = "TENANT")
    void commentOver500CharsReturns400() throws Exception {
        String longComment = "a".repeat(501);
        String body = """
                {
                  "targetType": "LISTING",
                  "targetId": 10,
                  "reason": "OTHER",
                  "comment": "%s"
                }
                """.formatted(longComment);

        mockMvc.perform(post("/api/reports").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
        verify(reportService, never()).create(any());
    }

    @Test
    @WithMockUser(roles = "LANDLORD")
    void validReportFromLandlordReturns201() throws Exception {
        mockMvc.perform(post("/api/reports").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated());
        verify(reportService).create(any());
    }
}
