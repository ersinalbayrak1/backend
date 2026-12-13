package com.saglik.danisma.controller;

import com.saglik.danisma.dto.RandevuDtos.*;
import com.saglik.danisma.security.AuthUser;
import com.saglik.danisma.service.RandevuService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/randevular")
@RequiredArgsConstructor
public class RandevuController {

    private final RandevuService randevuService;

    @PostMapping
    @PreAuthorize("hasRole('HASTA')")
    @ResponseStatus(HttpStatus.CREATED)
    public RandevuDto olustur(@AuthenticationPrincipal AuthUser u, @Valid @RequestBody RandevuOlusturRequest istek) {
        return randevuService.olustur(u, istek);
    }

    /** Hasta: aldığı randevular, Doktor: kendisine verilen randevular */
    @GetMapping("/benim")
    @PreAuthorize("hasAnyRole('HASTA','DOKTOR')")
    public List<RandevuDto> benim(@AuthenticationPrincipal AuthUser u) {
        return randevuService.benim(u);
    }

    /** Admin: tüm randevular */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<RandevuDto> tumu() {
        return randevuService.tumu();
    }

    @GetMapping("/{id}")
    public RandevuDto getir(@AuthenticationPrincipal AuthUser u, @PathVariable Integer id) {
        return randevuService.getir(u, id);
    }

    @PutMapping("/{id}/onayla")
    @PreAuthorize("hasAnyRole('DOKTOR','ADMIN')")
    public RandevuDto onayla(@AuthenticationPrincipal AuthUser u, @PathVariable Integer id) {
        return randevuService.onayla(u, id);
    }

    /** Doktor görüşmeyi bitirir, not ve reçete yazar */
    @PutMapping("/{id}/tamamla")
    @PreAuthorize("hasRole('DOKTOR')")
    public RandevuDto tamamla(@AuthenticationPrincipal AuthUser u, @PathVariable Integer id,
                              @Valid @RequestBody RandevuTamamlaRequest istek) {
        return randevuService.tamamla(u, id, istek);
    }

    /** Hasta, doktor (kendi randevusu) veya admin iptal edebilir */
    @PutMapping("/{id}/iptal")
    public RandevuDto iptal(@AuthenticationPrincipal AuthUser u, @PathVariable Integer id) {
        return randevuService.iptal(u, id);
    }
}
