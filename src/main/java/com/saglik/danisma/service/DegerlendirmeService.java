package com.saglik.danisma.service;

import com.saglik.danisma.dto.DoktorDtos.DegerlendirmeDto;
import com.saglik.danisma.dto.DoktorDtos.DegerlendirmeRequest;
import com.saglik.danisma.entity.Degerlendirme;
import com.saglik.danisma.entity.Hasta;
import com.saglik.danisma.entity.Randevu;
import com.saglik.danisma.entity.RandevuDurum;
import com.saglik.danisma.exception.ApiException;
import com.saglik.danisma.repository.DegerlendirmeRepository;
import com.saglik.danisma.repository.HastaRepository;
import com.saglik.danisma.repository.RandevuRepository;
import com.saglik.danisma.security.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DegerlendirmeService {

    private final DegerlendirmeRepository degerlendirmeRepository;
    private final RandevuRepository randevuRepository;
    private final HastaRepository hastaRepository;

    /** Hasta sadece kendi, tamamlanmış ve daha önce değerlendirilmemiş randevusunu puanlayabilir. */
    @Transactional
    public DegerlendirmeDto ekle(AuthUser u, DegerlendirmeRequest r) {
        Hasta hasta = hastaRepository.findByKullaniciId(u.id())
                .orElseThrow(() -> ApiException.forbidden("Hasta profili bulunamadı"));
        Randevu randevu = randevuRepository.findById(r.randevuId())
                .orElseThrow(() -> ApiException.notFound("Randevu bulunamadı"));

        if (!randevu.getHasta().getId().equals(hasta.getId())) {
            throw ApiException.forbidden("Sadece kendi randevunuzu değerlendirebilirsiniz");
        }
        if (randevu.getDurum() != RandevuDurum.tamamlandi) {
            throw ApiException.badRequest("Sadece tamamlanmış randevular değerlendirilebilir");
        }
        if (degerlendirmeRepository.existsByRandevuId(randevu.getId())) {
            throw ApiException.conflict("Bu randevu zaten değerlendirilmiş");
        }

        Degerlendirme d = new Degerlendirme();
        d.setRandevu(randevu);
        d.setPuan(r.puan());
        d.setYorum(r.yorum());
        degerlendirmeRepository.save(d);
        return DegerlendirmeDto.from(d);
    }
}
