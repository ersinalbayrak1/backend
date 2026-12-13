package com.saglik.danisma.controller;

import com.saglik.danisma.dto.DoktorDtos.DegerlendirmeDto;
import com.saglik.danisma.dto.DoktorDtos.DegerlendirmeRequest;
import com.saglik.danisma.security.AuthUser;
import com.saglik.danisma.service.DegerlendirmeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/degerlendirmeler")
@RequiredArgsConstructor
public class DegerlendirmeController {

    private final DegerlendirmeService degerlendirmeService;

    @PostMapping
    @PreAuthorize("hasRole('HASTA')")
    @ResponseStatus(HttpStatus.CREATED)
    public DegerlendirmeDto ekle(@AuthenticationPrincipal AuthUser u, @Valid @RequestBody DegerlendirmeRequest istek) {
        return degerlendirmeService.ekle(u, istek);
    }
}
