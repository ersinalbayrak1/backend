package com.saglik.danisma.dto;

import com.saglik.danisma.entity.Degerlendirme;
import com.saglik.danisma.entity.Doktor;
import com.saglik.danisma.entity.Kullanici;
import com.saglik.danisma.entity.UzmanlikAlani;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class DoktorDtos {

    private DoktorDtos() {
    }

    public record DoktorDto(Integer id, String ad, String soyad, String unvan,
                            Integer uzmanlikId, String uzmanlik, Integer deneyimYili, String biyografi,
                            BigDecimal seansUcreti, Boolean onaylandiMi,
                            double ortalamaPuan, long degerlendirmeSayisi) {

        public static DoktorDto from(Doktor d, double ortalamaPuan, long degerlendirmeSayisi) {
            Kullanici k = d.getKullanici();
            return new DoktorDto(d.getId(), k.getAd(), k.getSoyad(), d.getUnvan(),
                    d.getUzmanlik().getId(), d.getUzmanlik().getAd(), d.getDeneyimYili(), d.getBiyografi(),
                    d.getSeansUcreti(), d.getOnaylandiMi(), ortalamaPuan, degerlendirmeSayisi);
        }
    }

    public record UzmanlikDto(Integer id, String ad) {
        public static UzmanlikDto from(UzmanlikAlani u) {
            return new UzmanlikDto(u.getId(), u.getAd());
        }
    }

    public record UzmanlikRequest(@NotBlank @Size(max = 100) String ad) {
    }

    public record DegerlendirmeRequest(
            @NotNull Integer randevuId,
            @NotNull @Min(1) @Max(5) Integer puan,
            @Size(max = 1000) String yorum) {
    }

    /** hastaAdi gizlilik için kısaltılır: "Burak K." */
    public record DegerlendirmeDto(Integer id, Integer randevuId, Integer puan, String yorum,
                                   String hastaAdi, LocalDateTime tarih) {

        public static DegerlendirmeDto from(Degerlendirme d) {
            Kullanici k = d.getRandevu().getHasta().getKullanici();
            String kisaAd = k.getAd() + " " + k.getSoyad().charAt(0) + ".";
            return new DegerlendirmeDto(d.getId(), d.getRandevu().getId(), d.getPuan(), d.getYorum(),
                    kisaAd, d.getOlusturmaTarihi());
        }
    }
}
