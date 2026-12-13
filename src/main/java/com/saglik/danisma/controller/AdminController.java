package com.saglik.danisma.controller;

import com.saglik.danisma.dto.AuthDtos.KullaniciDto;
import com.saglik.danisma.dto.DoktorDtos.DoktorDto;
import com.saglik.danisma.security.AuthUser;
import com.saglik.danisma.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** /api/admin/** — sadece ADMIN (SecurityConfig + @PreAuthorize) */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/kullanicilar")
    public List<KullaniciDto> kullanicilar() {
        return adminService.kullanicilar();
    }

    /** PUT /api/admin/kullanicilar/5/aktif?deger=false */
    @PutMapping("/kullanicilar/{id}/aktif")
    public KullaniciDto aktiflik(@AuthenticationPrincipal AuthUser admin, @PathVariable Integer id,
                                 @RequestParam boolean deger) {
        return adminService.aktiflikDegistir(admin, id, deger);
    }

    @GetMapping("/doktorlar/onay-bekleyen")
    public List<DoktorDto> onayBekleyenDoktorlar() {
        return adminService.onayBekleyenDoktorlar();
    }

    @PutMapping("/doktorlar/{id}/onayla")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void doktorOnayla(@PathVariable Integer id) {
        adminService.doktorOnayla(id);
    }
}
