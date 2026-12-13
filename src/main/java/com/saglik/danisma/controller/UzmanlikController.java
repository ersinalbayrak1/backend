package com.saglik.danisma.controller;

import com.saglik.danisma.dto.DoktorDtos.UzmanlikDto;
import com.saglik.danisma.dto.DoktorDtos.UzmanlikRequest;
import com.saglik.danisma.entity.UzmanlikAlani;
import com.saglik.danisma.exception.ApiException;
import com.saglik.danisma.repository.DoktorRepository;
import com.saglik.danisma.repository.UzmanlikRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/uzmanliklar")
@RequiredArgsConstructor
public class UzmanlikController {

    private final UzmanlikRepository uzmanlikRepository;
    private final DoktorRepository doktorRepository;

    /** Herkese açık */
    @GetMapping
    public List<UzmanlikDto> listele() {
        return uzmanlikRepository.findAllByOrderByAdAsc().stream().map(UzmanlikDto::from).toList();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public UzmanlikDto ekle(@Valid @RequestBody UzmanlikRequest istek) {
        if (uzmanlikRepository.existsByAdIgnoreCase(istek.ad().trim())) {
            throw ApiException.conflict("Bu uzmanlık alanı zaten var");
        }
        UzmanlikAlani u = new UzmanlikAlani();
        u.setAd(istek.ad().trim());
        return UzmanlikDto.from(uzmanlikRepository.save(u));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sil(@PathVariable Integer id) {
        if (!uzmanlikRepository.existsById(id)) {
            throw ApiException.notFound("Uzmanlık alanı bulunamadı");
        }
        if (doktorRepository.existsByUzmanlikId(id)) {
            throw ApiException.conflict("Bu uzmanlık alanında doktor olduğu için silinemez");
        }
        uzmanlikRepository.deleteById(id);
    }
}
