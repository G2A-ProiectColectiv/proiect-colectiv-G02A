package ro.rentalplatform.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                  JwtAuthFilter jwtAuthFilter,
                                                  RestAuthenticationEntryPoint authEntryPoint,
                                                  RestAccessDeniedHandler accessDeniedHandler,
                                                  CorsConfig corsConfig) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(authEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/uploads/**").permitAll()
                        .requestMatchers("/actuator/health").permitAll()
                        // „Anunțurile mele” rămân doar pentru proprietari; regula trebuie să stea
                        // înaintea celei publice, altfel /api/listings/{id} ar prinde și /mine.
                        .requestMatchers(HttpMethod.GET, "/api/listings/mine", "/api/listings/mine/**")
                                .hasRole("LANDLORD")
                        // Căutarea, harta și detaliile anunțurilor sunt publice (CAUT-01, DET-01).
                        .requestMatchers(HttpMethod.GET, "/api/listings", "/api/listings/map", "/api/listings/{id}")
                                .permitAll()
                        // Facilitățile din apropiere și traseele sunt publice, doar pentru anunțuri ACTIVE (ZONA-01, TRASEU-03, NF-25).
                        .requestMatchers(HttpMethod.GET, "/api/listings/{id}/nearby", "/api/listings/{id}/routes")
                                .permitAll()
                        // „Cererile mele” rămân doar pentru chiriași; regula stă înaintea celei publice.
                        .requestMatchers(HttpMethod.GET, "/api/requests/mine", "/api/requests/mine/**")
                                .hasRole("TENANT")
                        // Căutarea și detaliile cererilor sunt publice; telefonul chiriașului doar pentru autentificați.
                        .requestMatchers(HttpMethod.GET, "/api/requests", "/api/requests/{id}")
                                .permitAll()
                        // Handshake-ul WebSocket e permis; autentificarea se face la CONNECT, în JwtChannelInterceptor.
                        .requestMatchers("/ws", "/ws/**").permitAll()
                        // Chatul (CHAT-18): doar chiriași și proprietari, adminul primește 403.
                        .requestMatchers("/api/conversations/**", "/api/chat/**")
                                .hasAnyRole("TENANT", "LANDLORD")
                        // Dezabonarea din email funcționează fără autentificare (ALERT-09).
                        .requestMatchers("/api/alerts/unsubscribe", "/api/alerts/unsubscribe/**").permitAll()
                        // Căutările salvate: doar chiriași (CAUT-10).
                        .requestMatchers("/api/saved-searches/**").hasRole("TENANT")
                        // Raportările: doar chiriași și proprietari (RAP-01, adminul primește 403).
                        .requestMatchers("/api/reports/**").hasAnyRole("TENANT", "LANDLORD")
                        // Verificările: doar proprietari (VER-01).
                        .requestMatchers("/api/verifications/**").hasRole("LANDLORD")
                        // Panoul de administrare (ADM-02, PADM-04).
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
