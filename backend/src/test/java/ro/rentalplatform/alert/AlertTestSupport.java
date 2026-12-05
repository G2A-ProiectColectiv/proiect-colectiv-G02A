package ro.rentalplatform.alert;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ro.rentalplatform.AbstractIntegrationTest;
import ro.rentalplatform.notification.EmailService;

import java.time.Instant;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Baza testelor de alerte: bază de date reală, emailul înlocuit cu un mock și un ceas pe care testul îl mută
 * (joburile programate nu pornesc în teste, deci testele le apelează direct).
 */
@AutoConfigureMockMvc
@Import(AlertTestSupport.FixedClockConfig.class)
public abstract class AlertTestSupport extends AbstractIntegrationTest {

    protected static final Instant START = Instant.parse("2026-12-05T10:00:00Z");
    private static final String PASSWORD = "parola123";

    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        MutableClock testClock() {
            return new MutableClock(START);
        }
    }

    @Autowired
    protected MockMvc mockMvc;
    @Autowired
    protected MutableClock clock;
    @Autowired
    protected JdbcTemplate jdbc;

    @MockitoBean
    protected EmailService emailService;

    @BeforeEach
    void resetClock() {
        clock.set(START);
    }

    protected String registerAndLogin(String email, String role) throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "email": "%s", "password": "%s", "firstName": "Ion", "lastName": "Popescu", "role": "%s" }
                    """.formatted(email, PASSWORD, role)))
            .andExpect(status().isCreated());
        String body = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "email": "%s", "password": "%s" }
                    """.formatted(email, PASSWORD)))
            .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    protected long createListing(String landlordToken, String city, String currency, int price) throws Exception {
        String body = mockMvc.perform(post("/api/listings")
                .header("Authorization", "Bearer " + landlordToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "title": "Apartament %s", "description": "Luminos", "type": "APARTMENT", "price": %d,
                      "currency": "%s", "rooms": 2, "bathrooms": 1, "areaSqm": 55, "address": "Str. 1",
                      "city": "%s", "amenities": [], "availableFrom": "%s", "googleMapsUrl": "44.4268, 26.1025" }
                    """.formatted(city, price, currency, city, LocalDate.now().plusMonths(1))))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    protected long createSearch(String tenantToken, String name, String filtersJson, String frequency)
            throws Exception {
        String body = mockMvc.perform(post("/api/saved-searches")
                .header("Authorization", "Bearer " + tenantToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "name": "%s", "filters": %s, "frequency": "%s" }
                    """.formatted(name, filtersJson, frequency)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    protected int deliveries(long searchId) {
        return jdbc.queryForObject("select count(*) from alert_deliveries where saved_search_id = ?",
                Integer.class, searchId);
    }

    protected int pendingDeliveries(long searchId) {
        return jdbc.queryForObject(
                "select count(*) from alert_deliveries where saved_search_id = ? and sent_at is null",
                Integer.class, searchId);
    }
}
