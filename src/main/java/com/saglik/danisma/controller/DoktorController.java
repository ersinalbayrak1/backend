package com.saglik.danisma.controller;

import com.saglik.danisma.dto.DoktorDtos.DegerlendirmeDto;
import com.saglik.danisma.dto.DoktorDtos.DoktorDto;
import com.saglik.danisma.service.DoktorService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Tüm GET uçları herkese açık (SecurityConfig). */
@RestController
@RequestMapping("/api/doktorlar")
@RequiredArgsConstructor
public class DoktorController {

    private final DoktorService doktorService;

    /** GET /api/doktorlar  veya  /api/doktorlar?uzmanlikId=1 */
    @GetMapping
    public List<DoktorDto> listele(@RequestParam(required = false) Integer uzmanlikId) {
        return doktorService.listele(uzmanlikId);
    }

    @GetMapping("/{id}")
    public DoktorDto getir(@PathVariable Integer id) {
        return doktorService.getir(id);
    }

    @GetMapping("/{id}/degerlendirmeler")
    public List<DegerlendirmeDto> degerlendirmeler(@PathVariable Integer id) {
        return doktorService.degerlendirmeler(id);
    }

    /** GET /api/doktorlar/1/dolu-saatler?tarih=2026-11-25 */
    @GetMapping("/{id}/dolu-saatler")
    public List<LocalTime> doluSaatler(@PathVariable Integer id,
                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tarih) {
        return doktorService.doluSaatler(id, tarih);
    }
}
