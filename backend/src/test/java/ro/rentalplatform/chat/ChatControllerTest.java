package ro.rentalplatform.chat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ro.rentalplatform.chat.controller.ChatUnreadController;
import ro.rentalplatform.chat.controller.ConversationController;
import ro.rentalplatform.chat.controller.MessageController;
import ro.rentalplatform.chat.realtime.PresenceService;
import ro.rentalplatform.chat.service.ConversationService;
import ro.rentalplatform.chat.service.MessageService;
import ro.rentalplatform.chat.service.UnreadMessageCounter;
import ro.rentalplatform.security.CorsConfig;
import ro.rentalplatform.security.CurrentUserProvider;
import ro.rentalplatform.security.JwtService;
import ro.rentalplatform.security.RestAccessDeniedHandler;
import ro.rentalplatform.security.RestAuthenticationEntryPoint;
import ro.rentalplatform.security.SecurityConfig;
import ro.rentalplatform.user.repository.UserRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({ConversationController.class, MessageController.class, ChatUnreadController.class})
@Import({SecurityConfig.class, RestAuthenticationEntryPoint.class,
    RestAccessDeniedHandler.class, CorsConfig.class})
class ChatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConversationService conversationService;

    @MockitoBean
    private MessageService messageService;

    @MockitoBean
    private UnreadMessageCounter unreadMessageCounter;

    @MockitoBean
    private PresenceService presenceService;

    @MockitoBean
    private CurrentUserProvider currentUserProvider;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCannotUseChat() throws Exception {
        mockMvc.perform(get("/api/conversations")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/chat/unread-count")).andExpect(status().isForbidden());
        mockMvc.perform(post("/api/conversations/1/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"body\":\"salut\"}"))
            .andExpect(status().isForbidden());
    }

    @Test
    void anonymousGets401() throws Exception {
        mockMvc.perform(get("/api/conversations")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "TENANT")
    void messageLongerThan2000CharactersIsRejected() throws Exception {
        String body = "{\"body\":\"" + "a".repeat(2001) + "\"}";

        mockMvc.perform(post("/api/conversations/1/messages")
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fieldErrors[0].field").value("body"));
    }

    @Test
    @WithMockUser(roles = "TENANT")
    void blankMessageIsRejected() throws Exception {
        mockMvc.perform(post("/api/conversations/1/messages")
                .contentType(MediaType.APPLICATION_JSON).content("{\"body\":\"   \"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "TENANT")
    void startRequiresExactlyOneTarget() throws Exception {
        mockMvc.perform(post("/api/conversations")
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/conversations")
                .contentType(MediaType.APPLICATION_JSON).content("{\"listingId\":1,\"requestId\":2}"))
            .andExpect(status().isBadRequest());
    }
}
