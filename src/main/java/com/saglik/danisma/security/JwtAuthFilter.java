package com.saglik.danisma.security;

import com.saglik.danisma.repository.KullaniciRepository;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * Her istekte "Authorization: Bearer <token>" başlığını okur.
 * Token geçerliyse ve kullanıcı hâlâ aktifse, kullanıcıyı rolüyle (ROLE_ADMIN / ROLE_DOKTOR / ROLE_HASTA)
 * SecurityContext'e koyar.
 */
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final KullaniciRepository kullaniciRepository;

    public JwtAuthFilter(JwtService jwtService, KullaniciRepository kullaniciRepository) {
        this.jwtService = jwtService;
        this.kullaniciRepository = kullaniciRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String baslik = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (baslik != null && baslik.startsWith("Bearer ")) {
            try {
                AuthUser kullanici = jwtService.coz(baslik.substring(7));
                // Admin tarafından pasife alınan kullanıcının token'ı hemen geçersiz olsun
                if (kullaniciRepository.existsByIdAndAktifMiTrue(kullanici.id())) {
                    // Locale.ROOT önemli: Türkçe sistemde "admin".toUpperCase() -> "ADMİN" olur
                    String yetki = "ROLE_" + kullanici.rol().toUpperCase(Locale.ROOT);
                    var auth = new UsernamePasswordAuthenticationToken(
                            kullanici, null, List.of(new SimpleGrantedAuthority(yetki)));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (JwtException | IllegalArgumentException e) {
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
