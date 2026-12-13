package com.saglik.danisma.controller;

import com.saglik.danisma.dto.AuthDtos.*;
import com.saglik.danisma.security.AuthUser;
import com.saglik.danisma.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** Hasta kaydı (herkese açık) */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse hastaKayit(@Valid @RequestBody HastaKayitRequest istek) {
        return authService.hastaKayit(istek);
    }

    /** Doktor başvurusu (herkese açık, admin onayı gerekir) */
    @PostMapping("/register/doktor")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse doktorKayit(@Valid @RequestBody DoktorKayitRequest istek) {
        return authService.doktorKayit(istek);
    }

    @PostMapping("/login")
    public AuthResponse giris(@Valid @RequestBody LoginRequest istek) {
        return authService.giris(istek);
    }

    /** Token sahibinin bilgileri */
    @GetMapping("/me")
    public KullaniciDto ben(@AuthenticationPrincipal AuthUser kullanici) {
        return authService.ben(kullanici);
    }
}
