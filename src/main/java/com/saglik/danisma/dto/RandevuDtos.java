package com.saglik.danisma.dto;

import com.saglik.danisma.entity.Doktor;
import com.saglik.danisma.entity.Randevu;
import com.saglik.danisma.entity.RandevuDurum;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public final class RandevuDtos {

    private RandevuDtos() {
    }

    public record RandevuOlusturRequest(
            @NotNull Integer doktorId,
            @NotNull @FutureOrPresent(message = "Geçmiş bir tarihe randevu alınamaz") LocalDate tarih,
            @NotNull LocalTime saat,
            @Size(max = 2000) String sikayet) {
    }

    public record RandevuTamamlaRequest(
            @NotBlank String doktorNotu,
            String recete) {
    }

    public record RandevuDto(Integer id, LocalDate tarih, LocalTime saat, RandevuDurum durum,
                             String sikayet, String doktorNotu, String recete,
                             Integer doktorId, String doktorAdi, String uzmanlik,
                             Integer hastaId, String hastaAdi,
                             LocalDateTime olusturmaTarihi,
                             Integer verilenPuan) {   // değerlendirilmediyse null

        public static RandevuDto from(Randevu r) {
            return from(r, null);
        }

        public static RandevuDto from(Randevu r, Integer verilenPuan) {
            Doktor d = r.getDoktor();
            return new RandevuDto(r.getId(), r.getRandevuTarihi(), r.getRandevuSaati(), r.getDurum(),
                    r.getSikayet(), r.getDoktorNotu(), r.getRecete(),
                    d.getId(), d.getUnvan() + " " + d.getKullanici().getAdSoyad(), d.getUzmanlik().getAd(),
                    r.getHasta().getId(), r.getHasta().getKullanici().getAdSoyad(),
                    r.getOlusturmaTarihi(), verilenPuan);
        }
    }
}
