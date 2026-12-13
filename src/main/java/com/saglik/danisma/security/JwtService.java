package com.saglik.danisma.security;

import com.saglik.danisma.entity.Kullanici;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

/** JWT üretir ve doğrular. Token içinde: sub = kullanıcı id, email, rol. */
@Service
public class JwtService {

    private final SecretKey key;
    private final long gecerlilikMs;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-ms}") long gecerlilikMs) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.gecerlilikMs = gecerlilikMs;
    }

    public String uret(Kullanici k) {
        Date simdi = new Date();
        return Jwts.builder()
                .subject(String.valueOf(k.getId()))
                .claim("email", k.getEmail())
                .claim("rol", k.getRol().getAd())
                .issuedAt(simdi)
                .expiration(new Date(simdi.getTime() + gecerlilikMs))
                .signWith(key)
                .compact();
    }

    /** Geçersiz / süresi dolmuş token'da JwtException fırlatır. */
    public AuthUser coz(String token) {
        Claims c = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        return new AuthUser(Integer.valueOf(c.getSubject()), c.get("email", String.class), c.get("rol", String.class));
    }
}
