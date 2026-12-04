package ro.rentalplatform.savedsearch;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import ro.rentalplatform.AbstractIntegrationTest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Verificările din „Cum verifici că etapa e gata” (2.9), cu securitate și bază de date reale. */
@AutoConfigureMockMvc
class SavedSearchFlowIntegrationTest extends AbstractIntegrationTest {

    private static final String PASSWORD = "parola123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    private String registerAndLogin(String email, String role) throws Exception {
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

    private ResultActions create(String token, String json) throws Exception {
        return mockMvc.perform(post("/api/saved-searches")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(json));
    }

    private static String body(String name, String filters) {
        return "{ \"name\": \"" + name + "\", \"filters\": " + filters + " }";
    }

    private long createAndGetId(String token, String name, String filters) throws Exception {
        String response = create(token, body(name, filters)).andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(response, "$.id")).longValue();
    }

    private ResultActions authGet(String token, String url) throws Exception {
        return mockMvc.perform(get(url).header("Authorization", "Bearer " + token));
    }

    private void publishListing(String landlordToken, String city, String currency, int price) throws Exception {
        mockMvc.perform(post("/api/listings")
                .header("Authorization", "Bearer " + landlordToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "title": "Apartament", "description": "Luminos", "type": "APARTMENT", "price": %d,
                      "currency": "%s", "rooms": 2, "bathrooms": 1, "areaSqm": 55, "address": "Str. 1",
                      "city": "%s", "amenities": [], "availableFrom": "%s", "googleMapsUrl": "44.4268, 26.1025" }
                    """.formatted(price, currency, city, LocalDate.now().plusMonths(1))))
            .andExpect(status().isCreated());
    }

    @Test
    void savedSearchIsStoredAsJsonAndReturnedWithTheSameFilters() throws Exception {
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");

        create(tenant, """
            { "name": "Garsoniere Cluj", "sort": "price,asc", "frequency": "DAILY",
              "filters": { "city": "Cluj-Napoca", "minPrice": 200, "maxPrice": 400, "currency": "EUR",
                           "amenities": ["PARKING"] } }
            """)
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("Garsoniere Cluj"))
            .andExpect(jsonPath("$.frequency").value("DAILY"))
            .andExpect(jsonPath("$.sort").value("price,asc"))
            .andExpect(jsonPath("$.newMatches").value(0));

        authGet(tenant, "/api/saved-searches")
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].filters.city").value("Cluj-Napoca"))
            .andExpect(jsonPath("$[0].filters.currency").value("EUR"))
            .andExpect(jsonPath("$[0].filters.amenities[0]").value("PARKING"));

        // într-adevăr JSONB (obiect), nu un șir cu ghilimele
        assertEquals("Cluj-Napoca", jdbc.queryForObject("select filters->>'city' from saved_searches", String.class));
        assertEquals("object", jdbc.queryForObject("select jsonb_typeof(filters) from saved_searches", String.class));
    }

    @Test
    void frequencyDefaultsToOffAndNameIsRequired() throws Exception {
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");

        create(tenant, body("Fără alerte", "{}")).andExpect(status().isCreated())
            .andExpect(jsonPath("$.frequency").value("OFF"));
        create(tenant, "{ \"name\": \"  \", \"filters\": {} }").andExpect(status().isBadRequest());
        create(tenant, "{ \"filters\": {} }").andExpect(status().isBadRequest());
        create(tenant, "{ \"name\": \"x\" }").andExpect(status().isBadRequest());
    }

    @Test
    void eleventhSavedSearchIsRefused() throws Exception {
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        for (int i = 1; i <= 10; i++) {
            create(tenant, body("Căutarea " + i, "{}")).andExpect(status().isCreated());
        }

        create(tenant, body("Căutarea 11", "{}")).andExpect(status().isConflict());
    }

    @Test
    void invalidFiltersAndSortAreRejected() throws Exception {
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");

        create(tenant, body("Preț fără monedă", "{ \"minPrice\": 100 }"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fieldErrors[?(@.field == 'currency')]").exists());
        create(tenant, body("Filtru necunoscut", "{ \"color\": \"red\" }"))
            .andExpect(status().isBadRequest());
        create(tenant, "{ \"name\": \"Sortare\", \"sort\": \"price,asc\", \"filters\": { \"city\": \"Iași\" } }")
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fieldErrors[?(@.field == 'sort')]").exists());
        create(tenant, "{ \"name\": \"Sortare\", \"sort\": \"landlord,asc\", \"filters\": {} }")
            .andExpect(status().isBadRequest());
        create(tenant, "{ \"name\": \"Sortare\", \"sort\": \"price,asc\", \"filters\": { \"currency\": \"RON\" } }")
            .andExpect(status().isCreated());
    }

    @Test
    void onlyTenantsCanUseSavedSearches() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");

        authGet(landlord, "/api/saved-searches").andExpect(status().isForbidden());
        create(landlord, body("x", "{}")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/saved-searches")).andExpect(status().isUnauthorized());
    }

    @Test
    void anotherUsersSearchGives403AndMissingGives404() throws Exception {
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        String other = registerAndLogin("other@test.ro", "TENANT");
        long id = createAndGetId(tenant, "A mea", "{}");

        mockMvc.perform(delete("/api/saved-searches/" + id).header("Authorization", "Bearer " + other))
            .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/saved-searches/" + id).header("Authorization", "Bearer " + other)
                .contentType(MediaType.APPLICATION_JSON).content(body("furat", "{}")))
            .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/saved-searches/" + id + "/seen").header("Authorization", "Bearer " + other))
            .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/saved-searches/999999").header("Authorization", "Bearer " + tenant))
            .andExpect(status().isNotFound());
    }

    @Test
    void newMatchesCountsListingsCreatedSinceLastSeenAndSeenResetsIt() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long id = createAndGetId(tenant, "Cluj în euro",
                "{ \"city\": \"Cluj-Napoca\", \"currency\": \"EUR\" }");

        publishListing(landlord, "Cluj-Napoca", "EUR", 400);
        publishListing(landlord, "Cluj-Napoca", "EUR", 500);
        publishListing(landlord, "Cluj-Napoca", "RON", 2000);
        publishListing(landlord, "București", "EUR", 400);

        authGet(tenant, "/api/saved-searches").andExpect(jsonPath("$[0].newMatches").value(2));

        mockMvc.perform(post("/api/saved-searches/" + id + "/seen").header("Authorization", "Bearer " + tenant))
            .andExpect(status().isNoContent());
        authGet(tenant, "/api/saved-searches").andExpect(jsonPath("$[0].newMatches").value(0));

        publishListing(landlord, "Cluj-Napoca", "EUR", 450);
        authGet(tenant, "/api/saved-searches").andExpect(jsonPath("$[0].newMatches").value(1));
    }

    @Test
    void updateRenamesChangesFiltersAndFrequency() throws Exception {
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long id = createAndGetId(tenant, "Vechi", "{ \"city\": \"Iași\" }");

        mockMvc.perform(put("/api/saved-searches/" + id).header("Authorization", "Bearer " + tenant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ \"name\": \"Nou\", \"filters\": { \"city\": \"Brașov\" }, \"frequency\": \"WEEKLY\" }"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Nou"))
            .andExpect(jsonPath("$.filters.city").value("Brașov"))
            .andExpect(jsonPath("$.frequency").value("WEEKLY"));

        mockMvc.perform(patch("/api/saved-searches/" + id + "/alerts").header("Authorization", "Bearer " + tenant)
                .contentType(MediaType.APPLICATION_JSON).content("{ \"frequency\": \"OFF\" }"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.frequency").value("OFF"));
        mockMvc.perform(patch("/api/saved-searches/" + id + "/alerts").header("Authorization", "Bearer " + tenant)
                .contentType(MediaType.APPLICATION_JSON).content("{ \"frequency\": \"HOURLY\" }"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void deletingTheAccountDeletesTheSavedSearches() throws Exception {
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        createAndGetId(tenant, "Una", "{}");
        createAndGetId(tenant, "Două", "{}");
        assertEquals(2, jdbc.queryForObject("select count(*) from saved_searches", Integer.class));

        mockMvc.perform(delete("/api/users/me").header("Authorization", "Bearer " + tenant)
                .contentType(MediaType.APPLICATION_JSON).content("{\"password\": \"" + PASSWORD + "\"}"))
            .andExpect(status().isNoContent());

        assertEquals(0, jdbc.queryForObject("select count(*) from saved_searches", Integer.class));
    }

    @Test
    void searchEndpointRefusesPriceWithoutCurrencyButAcceptsItWith() throws Exception {
        mockMvc.perform(get("/api/listings").param("minPrice", "100"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fieldErrors[?(@.field == 'currency')]").exists());
        mockMvc.perform(get("/api/listings").param("minPrice", "100").param("currency", "EUR"))
            .andExpect(status().isOk());
    }
}
