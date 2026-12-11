package ro.rentalplatform.chat;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import ro.rentalplatform.AbstractIntegrationTest;
import ro.rentalplatform.listing.domain.ListingStatus;
import ro.rentalplatform.listing.repository.ListingRepository;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Verificările din „Cum verifici că etapa e gata” (2.7), cu securitate și bază de date reale. */
@AutoConfigureMockMvc
class ChatFlowIntegrationTest extends AbstractIntegrationTest {

    private static final String PASSWORD = "parola123";
    private static final String LOCATION = "44.4268, 26.1025";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ListingRepository listingRepository;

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

    private long createListing(String landlordToken) throws Exception {
        String body = mockMvc.perform(post("/api/listings")
                .header("Authorization", "Bearer " + landlordToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "title": "Apartament 2 camere", "description": "Luminos", "type": "APARTMENT",
                      "price": 450, "currency": "EUR", "rooms": 2, "bathrooms": 1, "areaSqm": 55,
                      "address": "Str. Exemplu 1", "city": "București", "amenities": [],
                      "availableFrom": "%s", "googleMapsUrl": "%s" }
                    """.formatted(LocalDate.now().plusMonths(1), LOCATION)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createRequest(String tenantToken) throws Exception {
        String body = mockMvc.perform(post("/api/requests")
                .header("Authorization", "Bearer " + tenantToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "title": "Caut garsonieră", "description": "Aproape de facultate", "desiredType": "STUDIO",
                      "budgetMin": 250, "budgetMax": 400, "currency": "EUR", "city": "București", "rooms": 1,
                      "desiredFrom": "%s" }
                    """.formatted(LocalDate.now().plusMonths(1))))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private ResultActions startForListing(String token, long listingId) throws Exception {
        return mockMvc.perform(post("/api/conversations")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"listingId\": " + listingId + "}"));
    }

    private long startForListingAndGetId(String token, long listingId) throws Exception {
        String body = startForListing(token, listingId).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private ResultActions send(String token, long conversationId, String text) throws Exception {
        return mockMvc.perform(post("/api/conversations/" + conversationId + "/messages")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"body\": \"" + text + "\"}"));
    }

    private ResultActions authGet(String token, String url) throws Exception {
        return mockMvc.perform(get(url).header("Authorization", "Bearer " + token));
    }

    private ResultActions authPost(String token, String url) throws Exception {
        return mockMvc.perform(post(url).header("Authorization", "Bearer " + token));
    }

    @Test
    void startingTwiceReturnsTheSameConversation() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long listingId = createListing(landlord);

        startForListing(tenant, listingId)
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.target.type").value("LISTING"))
            .andExpect(jsonPath("$.target.active").value(true))
            .andExpect(jsonPath("$.readOnly").value(false))
            .andExpect(jsonPath("$.otherParticipant.displayName").value("Ion Popescu"))
            .andExpect(jsonPath("$.otherParticipant.identityVerified").value(false));
        long first = startForListingAndGetId(tenant, listingId);

        startForListing(tenant, listingId)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(first));
    }

    @Test
    void emptyListingConversationIsInvisibleToTheLandlordUntilTheFirstMessage() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long listingId = createListing(landlord);
        long conversationId = startForListingAndGetId(tenant, listingId);

        assertEmptyConversationVisibleOnlyToInitiator(tenant, landlord, conversationId);
        startForListing(tenant, listingId)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(conversationId));

        assertVisibleToBothAfterFirstMessage(tenant, landlord, conversationId);
    }

    @Test
    void emptyRequestConversationIsInvisibleToTheTenantUntilTheFirstMessage() throws Exception {
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String body = mockMvc.perform(post("/api/conversations")
                .header("Authorization", "Bearer " + landlord)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"requestId\": " + createRequest(tenant) + "}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        long conversationId = ((Number) JsonPath.read(body, "$.id")).longValue();

        assertEmptyConversationVisibleOnlyToInitiator(landlord, tenant, conversationId);
        assertVisibleToBothAfterFirstMessage(landlord, tenant, conversationId);
    }

    private void assertEmptyConversationVisibleOnlyToInitiator(String initiator, String contacted,
                                                               long conversationId) throws Exception {
        String url = "/api/conversations/" + conversationId;
        authGet(initiator, "/api/conversations")
            .andExpect(jsonPath("$.items.length()").value(1))
            .andExpect(jsonPath("$.totalElements").value(1));
        authGet(initiator, url).andExpect(status().isOk());
        authGet(initiator, url + "/messages")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.messages.length()").value(0));
        authGet(initiator, "/api/chat/presence?userIds=" + userId(contacted))
            .andExpect(jsonPath("$.length()").value(1));

        authGet(contacted, "/api/conversations")
            .andExpect(jsonPath("$.items.length()").value(0))
            .andExpect(jsonPath("$.totalElements").value(0));
        authGet(contacted, "/api/chat/unread-count").andExpect(jsonPath("$.count").value(0));
        authGet(contacted, "/api/chat/presence?userIds=" + userId(initiator))
            .andExpect(jsonPath("$.length()").value(0));
        authGet(contacted, url).andExpect(status().isNotFound());
        authGet(contacted, url + "/messages").andExpect(status().isNotFound());
        send(contacted, conversationId, "salut").andExpect(status().isNotFound());
        authPost(contacted, url + "/read").andExpect(status().isNotFound());
        authPost(contacted, url + "/hide").andExpect(status().isNotFound());
        authPost(contacted, url + "/block").andExpect(status().isNotFound());
        authPost(contacted, url + "/unblock").andExpect(status().isNotFound());
    }

    private void assertVisibleToBothAfterFirstMessage(String initiator, String contacted,
                                                      long conversationId) throws Exception {
        String url = "/api/conversations/" + conversationId;
        send(initiator, conversationId, "primul mesaj").andExpect(status().isCreated());

        authGet(initiator, "/api/conversations").andExpect(jsonPath("$.items.length()").value(1));
        authGet(contacted, "/api/conversations")
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.items[0].id").value(conversationId))
            .andExpect(jsonPath("$.items[0].lastMessage.body").value("primul mesaj"))
            .andExpect(jsonPath("$.items[0].unreadCount").value(1));
        authGet(contacted, "/api/chat/unread-count").andExpect(jsonPath("$.count").value(1));
        authGet(contacted, "/api/chat/presence?userIds=" + userId(initiator))
            .andExpect(jsonPath("$.length()").value(1));
        authGet(contacted, url).andExpect(status().isOk());
        send(contacted, conversationId, "răspuns").andExpect(status().isCreated());
    }

    private long userId(String token) throws Exception {
        String body = authGet(token, "/api/users/me").andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    @Test
    void roleAndOwnershipRulesForStartingConversations() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long listingId = createListing(landlord);
        long requestId = createRequest(tenant);

        // proprietarul nu contactează un anunț, chiriașul nu contactează o cerere
        startForListing(landlord, listingId).andExpect(status().isForbidden());
        mockMvc.perform(post("/api/conversations")
                .header("Authorization", "Bearer " + tenant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"requestId\": " + requestId + "}"))
            .andExpect(status().isForbidden());

        // proprietarul contactează chiriașul pentru cerere
        mockMvc.perform(post("/api/conversations")
                .header("Authorization", "Bearer " + landlord)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"requestId\": " + requestId + "}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.target.type").value("REQUEST"));

        startForListing(tenant, 999_999L).andExpect(status().isNotFound());
    }

    @Test
    void outsiderGets404AndAdminlessRulesHold() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        String outsider = registerAndLogin("other@test.ro", "TENANT");
        long conversationId = startForListingAndGetId(tenant, createListing(landlord));

        authGet(outsider, "/api/conversations/" + conversationId).andExpect(status().isNotFound());
        authGet(outsider, "/api/conversations/" + conversationId + "/messages").andExpect(status().isNotFound());
        send(outsider, conversationId, "salut").andExpect(status().isNotFound());
        authPost(outsider, "/api/conversations/" + conversationId + "/read").andExpect(status().isNotFound());
        authPost(outsider, "/api/conversations/" + conversationId + "/hide").andExpect(status().isNotFound());
    }

    @Test
    void historyIsPagedWithCursorAndReadingMarksMessagesRead() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long conversationId = startForListingAndGetId(tenant, createListing(landlord));
        for (int i = 1; i <= 5; i++) {
            send(tenant, conversationId, "mesaj " + i).andExpect(status().isCreated());
        }

        authGet(landlord, "/api/chat/unread-count").andExpect(jsonPath("$.count").value(5));
        authGet(landlord, "/api/conversations")
            .andExpect(jsonPath("$.items[0].unreadCount").value(5))
            .andExpect(jsonPath("$.items[0].lastMessage.body").value("mesaj 5"));

        String page1 = authGet(landlord, "/api/conversations/" + conversationId + "/messages?size=2")
            .andExpect(jsonPath("$.messages.length()").value(2))
            .andExpect(jsonPath("$.messages[0].body").value("mesaj 5"))
            .andExpect(jsonPath("$.messages[0].read").value(false))
            .andReturn().getResponse().getContentAsString();
        int cursor = JsonPath.read(page1, "$.nextCursor");

        String page2 = authGet(landlord, "/api/conversations/" + conversationId + "/messages?size=2&before=" + cursor)
            .andExpect(jsonPath("$.messages[0].body").value("mesaj 3"))
            .andReturn().getResponse().getContentAsString();
        int cursor2 = JsonPath.read(page2, "$.nextCursor");

        authGet(landlord, "/api/conversations/" + conversationId + "/messages?size=2&before=" + cursor2)
            .andExpect(jsonPath("$.messages.length()").value(1))
            .andExpect(jsonPath("$.nextCursor").doesNotExist());

        authPost(landlord, "/api/conversations/" + conversationId + "/read").andExpect(status().isNoContent());
        authGet(landlord, "/api/chat/unread-count").andExpect(jsonPath("$.count").value(0));
        authGet(tenant, "/api/conversations/" + conversationId + "/messages")
            .andExpect(jsonPath("$.messages[0].read").value(true));
    }

    @Test
    void thirtyFirstMessageInAMinuteIsRefused() throws Exception {
        // Limitatorul ține starea pe id de utilizator, iar id-urile se repetă între teste (Flyway curăță
        // schema). Utilizatorii de umplutură ne dau id-uri pe care alte teste nu le folosesc.
        for (int i = 0; i < 10; i++) {
            registerAndLogin("filler" + i + "@test.ro", "TENANT");
        }
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long conversationId = startForListingAndGetId(tenant, createListing(landlord));

        for (int i = 0; i < 30; i++) {
            send(tenant, conversationId, "m").andExpect(status().isCreated());
        }
        send(tenant, conversationId, "m").andExpect(status().isTooManyRequests());
    }

    @Test
    void blockedConversationAcceptsNoMessagesButBlockedUserIsNotTold() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long conversationId = startForListingAndGetId(tenant, createListing(landlord));
        send(tenant, conversationId, "bună").andExpect(status().isCreated());

        authPost(landlord, "/api/conversations/" + conversationId + "/block").andExpect(status().isNoContent());

        authGet(landlord, "/api/conversations/" + conversationId)
            .andExpect(jsonPath("$.readOnly").value(true))
            .andExpect(jsonPath("$.readOnlyReason").value("BLOCKED_BY_ME"));
        send(landlord, conversationId, "salut").andExpect(status().isConflict());

        authGet(tenant, "/api/conversations/" + conversationId).andExpect(jsonPath("$.readOnly").value(false));
        send(tenant, conversationId, "salut").andExpect(status().isConflict());

        authPost(landlord, "/api/conversations/" + conversationId + "/unblock").andExpect(status().isNoContent());
        send(tenant, conversationId, "salut").andExpect(status().isCreated());
    }

    @Test
    void hiddenConversationReappearsOnNewMessageOrRestart() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long listingId = createListing(landlord);
        long conversationId = startForListingAndGetId(tenant, listingId);
        send(tenant, conversationId, "bună").andExpect(status().isCreated());

        authPost(tenant, "/api/conversations/" + conversationId + "/hide").andExpect(status().isNoContent());
        authGet(tenant, "/api/conversations").andExpect(jsonPath("$.items.length()").value(0));
        authGet(landlord, "/api/conversations").andExpect(jsonPath("$.items.length()").value(1));

        send(landlord, conversationId, "te aștept").andExpect(status().isCreated());
        authGet(tenant, "/api/conversations").andExpect(jsonPath("$.items.length()").value(1));

        authPost(tenant, "/api/conversations/" + conversationId + "/hide").andExpect(status().isNoContent());
        startForListing(tenant, listingId).andExpect(status().isOk());
        authGet(tenant, "/api/conversations").andExpect(jsonPath("$.items.length()").value(1));
    }

    @Test
    void inactiveListingKeepsConversationWithNoteButBlocksNewOnes() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        String otherTenant = registerAndLogin("other@test.ro", "TENANT");
        long listingId = createListing(landlord);
        long conversationId = startForListingAndGetId(tenant, listingId);

        var listing = listingRepository.findById(listingId).orElseThrow();
        listing.setStatus(ListingStatus.RENTED);
        listingRepository.save(listing);

        authGet(tenant, "/api/conversations/" + conversationId)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.target.active").value(false))
            .andExpect(jsonPath("$.readOnlyReason").value("TARGET_INACTIVE"));
        startForListing(tenant, listingId).andExpect(status().isOk());
        startForListing(otherTenant, listingId).andExpect(status().isConflict());

        listing.setStatus(ListingStatus.DELETED);
        listingRepository.save(listing);
        startForListing(otherTenant, listingId).andExpect(status().isNotFound());
        authGet(tenant, "/api/conversations/" + conversationId).andExpect(status().isOk());
    }

    @Test
    void conversationWithDeletedUserStaysAnonymousAndReadOnly() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long conversationId = startForListingAndGetId(tenant, createListing(landlord));
        send(tenant, conversationId, "salut").andExpect(status().isCreated());

        mockMvc.perform(delete("/api/users/me")
                .header("Authorization", "Bearer " + landlord)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"password\": \"" + PASSWORD + "\"}"))
            .andExpect(status().isNoContent());

        authGet(tenant, "/api/conversations/" + conversationId)
            .andExpect(jsonPath("$.otherParticipant.displayName").value("Utilizator șters"))
            .andExpect(jsonPath("$.readOnly").value(true))
            .andExpect(jsonPath("$.readOnlyReason").value("USER_DELETED"));
        authGet(tenant, "/api/conversations/" + conversationId + "/messages")
            .andExpect(jsonPath("$.messages.length()").value(1));
        send(tenant, conversationId, "mai ești?").andExpect(status().isConflict());
        assertEquals(1, listingRepository.count());
    }
}
