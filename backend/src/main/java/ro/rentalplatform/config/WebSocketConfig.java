package ro.rentalplatform.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.security.messaging.context.SecurityContextChannelInterceptor;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import ro.rentalplatform.chat.realtime.JwtChannelInterceptor;

import java.util.List;

/**
 * STOMP peste WebSocket: endpoint {@code /ws}, destinații pentru utilizator sub {@code /user/queue/**},
 * cadre de la client către {@code /app/**}. Autentificarea se face la {@code CONNECT}, în
 * {@link JwtChannelInterceptor}.
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final JwtChannelInterceptor jwtChannelInterceptor;
    private final List<String> allowedOrigins;
    private final long heartbeatMs;

    public WebSocketConfig(JwtChannelInterceptor jwtChannelInterceptor,
                           @Value("${app.cors.allowed-origins:http://localhost:3000}") List<String> allowedOrigins,
                           @Value("${app.websocket.heartbeat-ms:10000}") long heartbeatMs) {
        this.jwtChannelInterceptor = jwtChannelInterceptor;
        this.allowedOrigins = allowedOrigins;
        this.heartbeatMs = heartbeatMs;
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws").setAllowedOrigins(allowedOrigins.toArray(String[]::new));
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/queue", "/topic")
                .setHeartbeatValue(new long[] {heartbeatMs, heartbeatMs})
                .setTaskScheduler(webSocketHeartbeatScheduler());
        registry.setApplicationDestinationPrefixes("/app");
        registry.setUserDestinationPrefix("/user");
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        // Întâi autentificarea, apoi utilizatorul ajunge în SecurityContext pentru serviciile apelate din cadre.
        registration.interceptors(jwtChannelInterceptor, new SecurityContextChannelInterceptor());
    }

    @Bean
    public ThreadPoolTaskScheduler webSocketHeartbeatScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(1);
        scheduler.setThreadNamePrefix("ws-heartbeat-");
        return scheduler;
    }
}
