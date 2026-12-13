package com.saglik.danisma.service;

import com.saglik.danisma.dto.RandevuDtos.*;
import com.saglik.danisma.entity.*;
import com.saglik.danisma.exception.ApiException;
import com.saglik.danisma.repository.DegerlendirmeRepository;
import com.saglik.danisma.repository.DoktorRepository;
import com.saglik.danisma.repository.HastaRepository;
import com.saglik.danisma.repository.RandevuRepository;
import com.saglik.danisma.security.AuthUser;
import com.saglik.danisma.security.Roller;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Randevu durum akışı:
 *   beklemede --(doktor/admin onaylar)--> onaylandi --(doktor not yazar)--> tamamlandi
 *   beklemede / onaylandi --(hasta, doktor veya admin)--> iptal
 */
@Service
@RequiredArgsConstructor
public class RandevuService {

    private final RandevuRepository randevuRepository;
    private final HastaRepository hastaRepository;
    private final DoktorRepository doktorRepository;
    private final DegerlendirmeRepository degerlendirmeRepository;

    @Transactional
    public RandevuDto olustur(AuthUser u, RandevuOlusturRequest r) {
        Hasta hasta = hastaRepository.findByKullaniciId(u.id())
                .orElseThrow(() -> ApiException.forbidden("Hasta profili bulunamadı"));
        Doktor doktor = doktorRepository.findById(r.doktorId())
                .filter(d -> Boolean.TRUE.equals(d.getOnaylandiMi()))
                .orElseThrow(() -> ApiException.notFound("Doktor bulunamadı"));

        if (LocalDateTime.of(r.tarih(), r.saat()).isBefore(LocalDateTime.now())) {
            throw ApiException.badRequest("Geçmiş bir zamana randevu alınamaz");
        }
        if (randevuRepository.existsByDoktorIdAndRandevuTarihiAndRandevuSaatiAndDurumNot(
                doktor.getId(), r.tarih(), r.saat(), RandevuDurum.iptal)) {
            throw ApiException.conflict("Doktorun bu saati dolu, başka bir saat seçin");
        }

        Randevu randevu = new Randevu();
        randevu.setHasta(hasta);
        randevu.setDoktor(doktor);
        randevu.setRandevuTarihi(r.tarih());
        randevu.setRandevuSaati(r.saat());
        randevu.setSikayet(r.sikayet());
        randevu.setDurum(RandevuDurum.beklemede);
        // saveAndFlush: aynı anda gelen iki istekte DB'deki UNIQUE index hatası burada yakalansın
        randevuRepository.saveAndFlush(randevu);
        return RandevuDto.from(randevu);
    }

    /** Hasta ise kendi aldığı, doktor ise kendisine verilen randevular. */
    @Transactional(readOnly = true)
    public List<RandevuDto> benim(AuthUser u) {
        List<Randevu> liste = switch (u.rol()) {
            case Roller.HASTA -> hastaRepository.findByKullaniciId(u.id())
                    .map(h -> randevuRepository.findByHastaIdOrderByRandevuTarihiDescRandevuSaatiDesc(h.getId()))
                    .orElse(List.of());
            case Roller.DOKTOR -> doktorRepository.findByKullaniciId(u.id())
                    .map(d -> randevuRepository.findByDoktorIdOrderByRandevuTarihiDescRandevuSaatiDesc(d.getId()))
                    .orElse(List.of());
            default -> randevuRepository.findAllByOrderByRandevuTarihiDescRandevuSaatiDesc();
        };
        return dtoListesi(liste);
    }

    @Transactional(readOnly = true)
    public List<RandevuDto> tumu() {
        return dtoListesi(randevuRepository.findAllByOrderByRandevuTarihiDescRandevuSaatiDesc());
    }

    @Transactional(readOnly = true)
    public RandevuDto getir(AuthUser u, Integer id) {
        Randevu r = bul(id);
        erisimKontrol(u, r);
        return dtoListesi(List.of(r)).get(0);
    }

    @Transactional
    public RandevuDto onayla(AuthUser u, Integer id) {
        Randevu r = bul(id);
        erisimKontrol(u, r);
        if (r.getDurum() != RandevuDurum.beklemede) {
            throw ApiException.badRequest("Sadece 'beklemede' durumundaki randevular onaylanabilir");
        }
        r.setDurum(RandevuDurum.onaylandi);
        return RandevuDto.from(r);
    }

    @Transactional
    public RandevuDto tamamla(AuthUser u, Integer id, RandevuTamamlaRequest istek) {
        Randevu r = bul(id);
        erisimKontrol(u, r);
        if (r.getDurum() != RandevuDurum.onaylandi) {
            throw ApiException.badRequest("Sadece onaylanmış randevular tamamlanabilir");
        }
        r.setDoktorNotu(istek.doktorNotu());
        r.setRecete(istek.recete());
        r.setDurum(RandevuDurum.tamamlandi);
        return RandevuDto.from(r);
    }

    @Transactional
    public RandevuDto iptal(AuthUser u, Integer id) {
        Randevu r = bul(id);
        erisimKontrol(u, r);
        if (r.getDurum() != RandevuDurum.beklemede && r.getDurum() != RandevuDurum.onaylandi) {
            throw ApiException.badRequest("Tamamlanmış veya zaten iptal edilmiş randevu iptal edilemez");
        }
        r.setDurum(RandevuDurum.iptal);
        return RandevuDto.from(r);
    }

    // ------------------------------------------------------------------

    /** Randevuları, varsa hastanın verdiği puanla birlikte DTO'ya çevirir (tek sorguda). */
    private List<RandevuDto> dtoListesi(List<Randevu> liste) {
        if (liste.isEmpty()) return List.of();
        Map<Integer, Integer> puanlar = new HashMap<>();
        for (Object[] satir : degerlendirmeRepository.randevuPuanlari(liste.stream().map(Randevu::getId).toList())) {
            puanlar.put(((Number) satir[0]).intValue(), ((Number) satir[1]).intValue());
        }
        return liste.stream().map(r -> RandevuDto.from(r, puanlar.get(r.getId()))).toList();
    }

    private Randevu bul(Integer id) {
        return randevuRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Randevu bulunamadı"));
    }

    /** Admin her randevuya, hasta ve doktor sadece kendi randevusuna erişebilir. */
    private void erisimKontrol(AuthUser u, Randevu r) {
        boolean izinli = switch (u.rol()) {
            case Roller.ADMIN -> true;
            case Roller.HASTA -> r.getHasta().getKullanici().getId().equals(u.id());
            case Roller.DOKTOR -> r.getDoktor().getKullanici().getId().equals(u.id());
            default -> false;
        };
        if (!izinli) {
            throw ApiException.forbidden("Bu randevu üzerinde işlem yetkiniz yok");
        }
    }
}
