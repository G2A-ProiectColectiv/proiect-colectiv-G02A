package ro.rentalplatform.chat.realtime;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import ro.rentalplatform.security.JwtService;
import ro.rentalplatform.security.UserPrincipal;
import ro.rentalplatform.user.domain.Role;
import ro.rentalplatform.user.domain.UserStatus;
import ro.rentalplatform.user.dto.UserDto;
import ro.rentalplatform.user.service.UserService;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Autentificarea canalului STOMP (NF-19). La {@code CONNECT} validează JWT-ul din antetul {@code Authorization}
 * și acceptă doar TENANT și LANDLORD; la fiecare {@code SEND} și {@code SUBSCRIBE} verifică din nou că tokenul
 * nu a expirat. Clientul poate trimite doar către {@code /app/**} și se poate abona doar la {@code /user/queue/**}.
 */
@Component
public class JwtChannelInterceptor implements ChannelInterceptor {

    static final String TOKEN_EXPIRES_AT = "jwtExpiresAt";
    private static final String BEARER = "Bearer ";
    private static final String APP_PREFIX = "/app/";
    private static final String USER_QUEUE_PREFIX = "/user/queue/";

    private final JwtService jwtService;
    private final UserService userService;

    public JwtChannelInterceptor(JwtService jwtService, UserService userService) {
        this.jwtService = jwtService;
        this.userService = userService;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        StompCommand command = accessor == null ? null : accessor.getCommand();
        if (command == null) {
            return message;
        }
        switch (command) {
            case CONNECT -> authenticate(accessor);
            case SEND -> {
                requireLiveSession(accessor);
                requireDestinationPrefix(accessor, APP_PREFIX, "Trimiterea este permisă doar către /app/**.");
            }
            case SUBSCRIBE -> {
                requireLiveSession(accessor);
                requireDestinationPrefix(accessor, USER_QUEUE_PREFIX,
                        "Te poți abona doar la destinațiile tale /user/queue/**.");
            }
            default -> { }
        }
        return message;
    }

    private void authenticate(StompHeaderAccessor accessor) {
        String header = accessor.getFirstNativeHeader("Authorization");
        if (header == null || !header.startsWith(BEARER)) {
            throw refused("Autentificarea este obligatorie.");
        }
        String token = header.substring(BEARER.length());

        UserPrincipal principal;
        Instant expiresAt;
        try {
            principal = jwtService.parseToken(token);
            expiresAt = jwtService.getExpiration(token);
        } catch (RuntimeException ex) {
            throw refused("Token invalid sau expirat.");
        }

        UserDto user;
        try {
            user = userService.getById(principal.id());
        } catch (RuntimeException ex) {
            throw refused("Utilizatorul nu a fost găsit.");
        }
        boolean allowedRole = Role.TENANT.name().equals(user.role()) || Role.LANDLORD.name().equals(user.role());
        if (!UserStatus.ACTIVE.name().equals(user.status()) || !allowedRole) {
            throw refused("Nu ai dreptul să folosești chatul.");
        }

        accessor.setUser(new StompAuthentication(principal, user.role()));
        Map<String, Object> session = accessor.getSessionAttributes();
        if (session != null) {
            session.put(TOKEN_EXPIRES_AT, expiresAt);
        }
    }

    private void requireLiveSession(StompHeaderAccessor accessor) {
        Map<String, Object> session = accessor.getSessionAttributes();
        Object expiresAt = session == null ? null : session.get(TOKEN_EXPIRES_AT);
        if (accessor.getUser() == null || !(expiresAt instanceof Instant expiry)) {
            throw refused("Autentificarea este obligatorie.");
        }
        if (!Instant.now().isBefore(expiry)) {
            throw refused("Sesiunea a expirat.");
        }
    }

    private void requireDestinationPrefix(StompHeaderAccessor accessor, String prefix, String message) {
        String destination = accessor.getDestination();
        if (destination == null || !destination.startsWith(prefix)) {
            throw refused(message);
        }
    }

    private MessagingException refused(String message) {
        return new MessagingException(message);
    }

    /** Numele este id-ul utilizatorului: pe el se bazează adresarea {@code /user/{id}/queue/…}. */
    private static final class StompAuthentication extends UsernamePasswordAuthenticationToken {

        private final transient Long userId;

        StompAuthentication(UserPrincipal principal, String role) {
            super(principal, null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
            this.userId = principal.id();
        }

        @Override
        public String getName() {
            return String.valueOf(userId);
        }
    }
}
