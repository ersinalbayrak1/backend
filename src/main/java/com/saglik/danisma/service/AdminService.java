package com.saglik.danisma.service;

import com.saglik.danisma.dto.AuthDtos.KullaniciDto;
import com.saglik.danisma.dto.DoktorDtos.DoktorDto;
import com.saglik.danisma.entity.Doktor;
import com.saglik.danisma.entity.Kullanici;
import com.saglik.danisma.exception.ApiException;
import com.saglik.danisma.repository.DoktorRepository;
import com.saglik.danisma.repository.KullaniciRepository;
import com.saglik.danisma.security.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final KullaniciRepository kullaniciRepository;
    private final DoktorRepository doktorRepository;
    private final DoktorService doktorService;

    @Transactional(readOnly = true)
    public List<KullaniciDto> kullanicilar() {
        return kullaniciRepository.findAll(Sort.by("id")).stream()
                .map(k -> KullaniciDto.from(k, null))
                .toList();
    }

    @Transactional
    public KullaniciDto aktiflikDegistir(AuthUser admin, Integer kullaniciId, boolean aktif) {
        if (admin.id().equals(kullaniciId)) {
            throw ApiException.badRequest("Kendi hesabınızın durumunu değiştiremezsiniz");
        }
        Kullanici k = kullaniciRepository.findById(kullaniciId)
                .orElseThrow(() -> ApiException.notFound("Kullanıcı bulunamadı"));
        k.setAktifMi(aktif);
        return KullaniciDto.from(k, null);
    }

    @Transactional(readOnly = true)
    public List<DoktorDto> onayBekleyenDoktorlar() {
        return doktorService.onayBekleyenler();
    }

    @Transactional
    public void doktorOnayla(Integer doktorId) {
        Doktor d = doktorRepository.findById(doktorId)
                .orElseThrow(() -> ApiException.notFound("Doktor bulunamadı"));
        d.setOnaylandiMi(true);
    }
}
