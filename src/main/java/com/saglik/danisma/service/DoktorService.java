package com.saglik.danisma.service;

import com.saglik.danisma.dto.DoktorDtos.DegerlendirmeDto;
import com.saglik.danisma.dto.DoktorDtos.DoktorDto;
import com.saglik.danisma.entity.Doktor;
import com.saglik.danisma.entity.Randevu;
import com.saglik.danisma.entity.RandevuDurum;
import com.saglik.danisma.exception.ApiException;
import com.saglik.danisma.repository.DegerlendirmeRepository;
import com.saglik.danisma.repository.DoktorRepository;
import com.saglik.danisma.repository.RandevuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DoktorService {

    private final DoktorRepository doktorRepository;
    private final DegerlendirmeRepository degerlendirmeRepository;
    private final RandevuRepository randevuRepository;

    /** Onaylı doktorlar, isteğe bağlı uzmanlık filtresiyle. */
    public List<DoktorDto> listele(Integer uzmanlikId) {
        List<Doktor> doktorlar = (uzmanlikId == null)
                ? doktorRepository.findByOnaylandiMiTrueOrderByIdAsc()
                : doktorRepository.findByOnaylandiMiTrueAndUzmanlikIdOrderByIdAsc(uzmanlikId);
        return dtoListesi(doktorlar);
    }

    public DoktorDto getir(Integer id) {
        Doktor d = doktorRepository.findById(id)
                .filter(x -> Boolean.TRUE.equals(x.getOnaylandiMi()))
                .orElseThrow(() -> ApiException.notFound("Doktor bulunamadı"));
        return dtoListesi(List.of(d)).get(0);
    }

    public List<DoktorDto> onayBekleyenler() {
        return dtoListesi(doktorRepository.findByOnaylandiMiFalseOrderByIdAsc());
    }

    public List<DegerlendirmeDto> degerlendirmeler(Integer doktorId) {
        return degerlendirmeRepository.findByRandevuDoktorIdOrderByOlusturmaTarihiDesc(doktorId)
                .stream().map(DegerlendirmeDto::from).toList();
    }

    /** Randevu alırken kullanılır: doktorun o gün dolu olan saatleri. */
    public List<LocalTime> doluSaatler(Integer doktorId, LocalDate tarih) {
        return randevuRepository
                .findByDoktorIdAndRandevuTarihiAndDurumNotOrderByRandevuSaatiAsc(doktorId, tarih, RandevuDurum.iptal)
                .stream().map(Randevu::getRandevuSaati).toList();
    }

    // ------------------------------------------------------------------

    private List<DoktorDto> dtoListesi(List<Doktor> doktorlar) {
        Map<Integer, Object[]> puanlar = new HashMap<>();
        for (Object[] satir : degerlendirmeRepository.doktorPuanOzetleri()) {
            puanlar.put(((Number) satir[0]).intValue(), satir);
        }
        return doktorlar.stream().map(d -> {
            Object[] p = puanlar.get(d.getId());
            double ortalama = (p == null) ? 0 : Math.round(((Number) p[1]).doubleValue() * 10) / 10.0;
            long sayi = (p == null) ? 0 : ((Number) p[2]).longValue();
            return DoktorDto.from(d, ortalama, sayi);
        }).toList();
    }
}
