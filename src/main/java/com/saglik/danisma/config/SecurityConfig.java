package com.saglik.danisma.config;

import com.saglik.danisma.repository.KullaniciRepository;
import com.saglik.danisma.security.JwtAuthFilter;
import com.saglik.danisma.security.JwtService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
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
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.util.List;

/**
 * Güvenlik ayarları:
 *  - Oturum (session) yok, her istek JWT ile doğrulanır (stateless)
 *  - Herkese açık: giriş, kayıt, doktor ve uzmanlık listeleri (GET)
 *  - /api/admin/** sadece ADMIN
 *  - Diğer rol kontrolleri controller'larda @PreAuthorize ile yapılır
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtService jwtService,
                                           KullaniciRepository kullaniciRepository) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/api/auth/login", "/api/auth/register", "/api/auth/register/doktor",
                                "/error").permitAll()
                        // Swagger UI ve OpenAPI dokümanı
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/doktorlar/**", "/api/uzmanliklar/**").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) ->
                                jsonHata(res, HttpServletResponse.SC_UNAUTHORIZED, "Giriş yapmanız gerekiyor"))
                        .accessDeniedHandler((req, res, ex) ->
                                jsonHata(res, HttpServletResponse.SC_FORBIDDEN, "Bu işlem için yetkiniz yok")))
                .addFilterBefore(new JwtAuthFilter(jwtService, kullaniciRepository),
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private static void jsonHata(HttpServletResponse res, int durum, String mesaj) throws IOException {
        res.setStatus(durum);
        res.setContentType("application/json;charset=UTF-8");
        res.getWriter().write("{\"durum\":" + durum + ",\"hata\":\"" + mesaj + "\"}");
    }

    /** Veritabanındaki pgcrypto bcrypt hash'leri ($2a$) ile uyumlu. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins}") String[] izinliAdresler) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(izinliAdresler));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
