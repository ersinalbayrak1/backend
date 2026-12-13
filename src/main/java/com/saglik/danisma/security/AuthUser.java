package com.saglik.danisma.security;

/**
 * Giriş yapmış kullanıcı (JWT içinden okunur).
 * Controller'larda @AuthenticationPrincipal AuthUser ile alınır.
 */
public record AuthUser(Integer id, String email, String rol) {

    public boolean isAdmin() {
        return Roller.ADMIN.equals(rol);
    }
}
