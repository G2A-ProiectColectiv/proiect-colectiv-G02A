package ro.rentalplatform.chat.realtime;

import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import ro.rentalplatform.security.JwtService;
import ro.rentalplatform.security.UserPrincipal;
import ro.rentalplatform.user.dto.UserDto;
import ro.rentalplatform.user.service.UserService;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JwtChannelInterceptorTest {

    private JwtService jwtService;
    private UserService userService;
    private JwtChannelInterceptor interceptor;

    @BeforeEach
    void setUp() {
        jwtService = mock(JwtService.class);
        userService = mock(UserService.class);
        interceptor = new JwtChannelInterceptor(jwtService, userService);
    }

    private static UserDto user(Long id, String role, String status) {
        return new UserDto(id, "u@test.ro", "Ion", "Popescu", null, null, null, role, status);
    }

    private void validToken(String token, Long id, String role, String status) {
        when(jwtService.parseToken(token)).thenReturn(new UserPrincipal(id, "u@test.ro", role));
        when(jwtService.getExpiration(token)).thenReturn(Instant.now().plusSeconds(3600));
        when(userService.getById(id)).thenReturn(user(id, role, status));
    }

    private static StompHeaderAccessor frame(StompCommand command, Map<String, Object> session) {
        StompHeaderAccessor accessor = StompHeaderAccessor.create(command);
        accessor.setSessionAttributes(session);
        accessor.setLeaveMutable(true);
        return accessor;
    }

    private static Message<?> message(StompHeaderAccessor accessor) {
        return MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
    }

    private StompHeaderAccessor connect(String authorization) {
        StompHeaderAccessor accessor = frame(StompCommand.CONNECT, new HashMap<>());
        if (authorization != null) {
            accessor.addNativeHeader("Authorization", authorization);
        }
        interceptor.preSend(message(accessor), null);
        return accessor;
    }

    private StompHeaderAccessor connectedSession() {
        validToken("good", 7L, "TENANT", "ACTIVE");
        return connect("Bearer good");
    }

    @Test
    void validTokenAuthenticatesTheSessionByUserId() {
        StompHeaderAccessor accessor = connectedSession();

        assertNotNull(accessor.getUser());
        assertEquals("7", accessor.getUser().getName());
    }

    @Test
    void missingTokenIsRefused() {
        assertThrows(MessagingException.class, () -> connect(null));
        assertThrows(MessagingException.class, () -> connect("Basic abc"));
    }

    @Test
    void invalidOrExpiredTokenIsRefused() {
        when(jwtService.parseToken("bad")).thenThrow(new IllegalArgumentException("invalid"));
        when(jwtService.parseToken("old")).thenThrow(mock(ExpiredJwtException.class));

        assertThrows(MessagingException.class, () -> connect("Bearer bad"));
        assertThrows(MessagingException.class, () -> connect("Bearer old"));
    }

    @Test
    void adminAndInactiveUsersAreRefused() {
        validToken("admin", 1L, "ADMIN", "ACTIVE");
        validToken("blocked", 2L, "TENANT", "BLOCKED");

        assertThrows(MessagingException.class, () -> connect("Bearer admin"));
        assertThrows(MessagingException.class, () -> connect("Bearer blocked"));
    }

    @Test
    void sendWithoutConnectIsRefused() {
        StompHeaderAccessor send = frame(StompCommand.SEND, new HashMap<>());
        send.setDestination("/app/chat.send");

        assertThrows(MessagingException.class, () -> interceptor.preSend(message(send), null));
    }

    @Test
    void sendAfterTokenExpiredIsRefused() {
        StompHeaderAccessor connected = connectedSession();
        connected.getSessionAttributes().put(JwtChannelInterceptor.TOKEN_EXPIRES_AT, Instant.now().minusSeconds(1));

        StompHeaderAccessor send = frame(StompCommand.SEND, connected.getSessionAttributes());
        send.setUser(connected.getUser());
        send.setDestination("/app/chat.send");

        assertThrows(MessagingException.class, () -> interceptor.preSend(message(send), null));
    }

    @Test
    void clientCanSendOnlyToAppDestinations() {
        StompHeaderAccessor connected = connectedSession();

        StompHeaderAccessor ok = frame(StompCommand.SEND, connected.getSessionAttributes());
        ok.setUser(connected.getUser());
        ok.setDestination("/app/chat.send");
        interceptor.preSend(message(ok), null);

        StompHeaderAccessor spoof = frame(StompCommand.SEND, connected.getSessionAttributes());
        spoof.setUser(connected.getUser());
        spoof.setDestination("/user/9/queue/messages");
        assertThrows(MessagingException.class, () -> interceptor.preSend(message(spoof), null));
    }

    @Test
    void clientCanSubscribeOnlyToItsOwnUserQueues() {
        StompHeaderAccessor connected = connectedSession();

        StompHeaderAccessor ok = frame(StompCommand.SUBSCRIBE, connected.getSessionAttributes());
        ok.setUser(connected.getUser());
        ok.setDestination("/user/queue/messages");
        interceptor.preSend(message(ok), null);

        StompHeaderAccessor topic = frame(StompCommand.SUBSCRIBE, connected.getSessionAttributes());
        topic.setUser(connected.getUser());
        topic.setDestination("/topic/anything");
        assertThrows(MessagingException.class, () -> interceptor.preSend(message(topic), null));
    }
}
