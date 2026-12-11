package ro.rentalplatform.chat.realtime;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.messaging.converter.JacksonJsonMessageConverter;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;
import ro.rentalplatform.AbstractIntegrationTest;

import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Doi clienți STOMP reali pe un server pornit: mesajul ajunge la destinatar, nu la un terț (2.8). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class ChatWebSocketIntegrationTest extends AbstractIntegrationTest {

    private static final String PASSWORD = "parola123";

    @LocalServerPort
    private int port;

    @Autowired
    private MockMvc mockMvc;

    private final List<WebSocketStompClient> clients = new ArrayList<>();

    @AfterEach
    void stopClients() {
        clients.forEach(WebSocketStompClient::stop);
    }

    // ---------------------------------------------------------------- REST helpers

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

    private long userId(String token) throws Exception {
        String body = mockMvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long startConversation(String landlord, String tenant) throws Exception {
        String listing = mockMvc.perform(post("/api/listings")
                .header("Authorization", "Bearer " + landlord)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "title": "Apartament", "description": "Luminos", "type": "APARTMENT", "price": 450,
                      "currency": "EUR", "rooms": 2, "bathrooms": 1, "areaSqm": 55, "address": "Str. 1",
                      "city": "București", "amenities": [], "availableFrom": "%s",
                      "googleMapsUrl": "44.4268, 26.1025" }
                    """.formatted(LocalDate.now().plusMonths(1))))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        long listingId = ((Number) JsonPath.read(listing, "$.id")).longValue();

        String conversation = mockMvc.perform(post("/api/conversations")
                .header("Authorization", "Bearer " + tenant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"listingId\": " + listingId + "}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(conversation, "$.id")).longValue();
    }

    private void sendOverRest(String token, long conversationId, String text) throws Exception {
        mockMvc.perform(post("/api/conversations/" + conversationId + "/messages")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"body\": \"" + text + "\"}"))
            .andExpect(status().isCreated());
    }

    // ---------------------------------------------------------------- STOMP helpers

    private WebSocketStompClient newClient() {
        WebSocketStompClient client = new WebSocketStompClient(new StandardWebSocketClient());
        client.setMessageConverter(new JacksonJsonMessageConverter());
        client.start();
        clients.add(client);
        return client;
    }

    private StompSession connect(String token) throws Exception {
        StompHeaders connectHeaders = new StompHeaders();
        if (token != null) {
            connectHeaders.add("Authorization", "Bearer " + token);
        }
        return newClient().connectAsync("ws://localhost:" + port + "/ws", new WebSocketHttpHeaders(),
                connectHeaders, new StompSessionHandlerAdapter() { }).get(5, TimeUnit.SECONDS);
    }

    @SuppressWarnings("unchecked")
    private BlockingQueue<Map<String, Object>> subscribe(StompSession session, String destination) {
        BlockingQueue<Map<String, Object>> received = new LinkedBlockingQueue<>();
        session.subscribe(destination, new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return Map.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                received.add((Map<String, Object>) payload);
            }
        });
        return received;
    }

    private static void awaitSubscriptions() throws InterruptedException {
        Thread.sleep(500);
    }

    // ---------------------------------------------------------------- tests

    @Test
    @SuppressWarnings("unchecked")
    void sentMessageReachesTheRecipientAndSenderButNotAThirdUser() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        String outsider = registerAndLogin("other@test.ro", "TENANT");
        long conversationId = startConversation(landlord, tenant);

        StompSession landlordSocket = connect(landlord);
        StompSession tenantSocket = connect(tenant);
        StompSession outsiderSocket = connect(outsider);
        BlockingQueue<Map<String, Object>> landlordMessages = subscribe(landlordSocket, "/user/queue/messages");
        BlockingQueue<Map<String, Object>> landlordUnread = subscribe(landlordSocket, "/user/queue/unread");
        BlockingQueue<Map<String, Object>> tenantMessages = subscribe(tenantSocket, "/user/queue/messages");
        BlockingQueue<Map<String, Object>> outsiderMessages = subscribe(outsiderSocket, "/user/queue/messages");
        awaitSubscriptions();

        tenantSocket.send("/app/chat.send", Map.of("conversationId", conversationId, "body", "Bună ziua"));

        Map<String, Object> toLandlord = landlordMessages.poll(5, TimeUnit.SECONDS);
        assertNotNull(toLandlord, "destinatarul primește mesajul");
        assertEquals("Bună ziua", ((Map<String, Object>) toLandlord.get("message")).get("body"));
        assertNotNull(tenantMessages.poll(5, TimeUnit.SECONDS), "expeditorul primește confirmarea");
        assertEquals(1, ((Number) landlordUnread.poll(5, TimeUnit.SECONDS).get("count")).intValue());
        assertNull(outsiderMessages.poll(1, TimeUnit.SECONDS), "un terț nu primește nimic");
    }

    @Test
    void messageSentOverRestIsAlsoDeliveredInRealTime() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long conversationId = startConversation(landlord, tenant);
        StompSession landlordSocket = connect(landlord);
        BlockingQueue<Map<String, Object>> landlordMessages = subscribe(landlordSocket, "/user/queue/messages");
        awaitSubscriptions();

        mockMvc.perform(post("/api/conversations/" + conversationId + "/messages")
                .header("Authorization", "Bearer " + tenant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"body\": \"prin REST\"}"))
            .andExpect(status().isCreated());

        assertNotNull(landlordMessages.poll(5, TimeUnit.SECONDS));
    }

    @Test
    void rejectedFrameReturnsAnErrorToTheSenderOnly() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        String outsider = registerAndLogin("other@test.ro", "TENANT");
        long conversationId = startConversation(landlord, tenant);
        StompSession outsiderSocket = connect(outsider);
        StompSession landlordSocket = connect(landlord);
        BlockingQueue<Map<String, Object>> outsiderErrors = subscribe(outsiderSocket, "/user/queue/errors");
        BlockingQueue<Map<String, Object>> landlordErrors = subscribe(landlordSocket, "/user/queue/errors");
        awaitSubscriptions();

        outsiderSocket.send("/app/chat.send", Map.of("conversationId", conversationId, "body", "intrus"));

        Map<String, Object> error = outsiderErrors.poll(5, TimeUnit.SECONDS);
        assertNotNull(error);
        assertEquals(404, ((Number) error.get("status")).intValue());
        assertNull(landlordErrors.poll(1, TimeUnit.SECONDS));
    }

    @Test
    void typingAndPresenceReachOnlyConversationPartners() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        String outsider = registerAndLogin("other@test.ro", "TENANT");
        long conversationId = startConversation(landlord, tenant);
        sendOverRest(tenant, conversationId, "salut");
        long tenantId = userId(tenant);

        StompSession landlordSocket = connect(landlord);
        StompSession outsiderSocket = connect(outsider);
        BlockingQueue<Map<String, Object>> landlordTyping = subscribe(landlordSocket, "/user/queue/typing");
        BlockingQueue<Map<String, Object>> landlordPresence = subscribe(landlordSocket, "/user/queue/presence");
        BlockingQueue<Map<String, Object>> outsiderPresence = subscribe(outsiderSocket, "/user/queue/presence");
        awaitSubscriptions();

        StompSession tenantSocket = connect(tenant);
        Map<String, Object> online = landlordPresence.poll(5, TimeUnit.SECONDS);
        assertNotNull(online);
        assertEquals(tenantId, ((Number) online.get("userId")).longValue());
        assertEquals(true, online.get("online"));

        tenantSocket.send("/app/chat.typing", Map.of("conversationId", conversationId, "typing", true));
        Map<String, Object> typing = landlordTyping.poll(5, TimeUnit.SECONDS);
        assertNotNull(typing);
        assertEquals(true, typing.get("typing"));

        // REST: doar partenerii apar în răspuns
        long outsiderId = userId(outsider);
        mockMvc.perform(get("/api/chat/presence?userIds=" + tenantId + "," + outsiderId)
                .header("Authorization", "Bearer " + landlord))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].userId").value(tenantId))
            .andExpect(jsonPath("$[0].online").value(true));

        tenantSocket.disconnect();
        Map<String, Object> offline = landlordPresence.poll(5, TimeUnit.SECONDS);
        assertNotNull(offline);
        assertEquals(false, offline.get("online"));
        assertNull(outsiderPresence.poll(1, TimeUnit.SECONDS), "un terț nu află cine e online");
    }

    @Test
    void contactedPersonGetsNoRealtimeEventsBeforeTheFirstMessage() throws Exception {
        // Sesiunile din testele anterioare pot rămâne deschise, iar id-urile se repetă (Flyway curăță schema).
        // Utilizatorii de umplutură ne dau id-uri care nu par deja online.
        for (int i = 0; i < 10; i++) {
            registerAndLogin("filler" + i + "@test.ro", "TENANT");
        }
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long conversationId = startConversation(landlord, tenant);

        StompSession landlordSocket = connect(landlord);
        BlockingQueue<Map<String, Object>> landlordMessages = subscribe(landlordSocket, "/user/queue/messages");
        BlockingQueue<Map<String, Object>> landlordTyping = subscribe(landlordSocket, "/user/queue/typing");
        BlockingQueue<Map<String, Object>> landlordPresence = subscribe(landlordSocket, "/user/queue/presence");
        awaitSubscriptions();

        StompSession tenantSocket = connect(tenant);
        tenantSocket.send("/app/chat.typing", Map.of("conversationId", conversationId, "typing", true));

        assertNull(landlordPresence.poll(1, TimeUnit.SECONDS), "nu află că cel care îl contactează e online");
        assertNull(landlordTyping.poll(1, TimeUnit.SECONDS), "nu află că i se scrie");

        tenantSocket.send("/app/chat.send", Map.of("conversationId", conversationId, "body", "Bună ziua"));
        assertNotNull(landlordMessages.poll(5, TimeUnit.SECONDS));

        tenantSocket.send("/app/chat.typing", Map.of("conversationId", conversationId, "typing", true));
        assertNotNull(landlordTyping.poll(5, TimeUnit.SECONDS));
        tenantSocket.disconnect();
        assertNotNull(landlordPresence.poll(5, TimeUnit.SECONDS));
    }

    @Test
    void connectionWithoutValidTokenIsRefused() {
        assertThrows(Exception.class, () -> connect(null));
        assertThrows(Exception.class, () -> connect("not-a-jwt"));
    }

    @Test
    void presenceRequestWithTooManyIdsIsRejected() throws Exception {
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        StringBuilder ids = new StringBuilder("1");
        for (int i = 2; i <= 51; i++) {
            ids.append(',').append(i);
        }

        mockMvc.perform(get("/api/chat/presence?userIds=" + ids).header("Authorization", "Bearer " + tenant))
            .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/chat/presence").header("Authorization", "Bearer " + tenant))
            .andExpect(status().isBadRequest());
    }
}
