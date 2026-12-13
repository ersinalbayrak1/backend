package com.saglik.danisma.dto;

import com.saglik.danisma.entity.Kullanici;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String sifre) {
    }

    public record HastaKayitRequest(
            @NotBlank @Size(max = 50) String ad,
            @NotBlank @Size(max = 50) String soyad,
            @NotBlank @Email @Size(max = 120) String email,
            @NotBlank @Size(min = 6, max = 72, message = "Şifre 6-72 karakter olmalı") String sifre,
            @Size(max = 20) String telefon,
            @Pattern(regexp = "^[1-9][0-9]{10}$", message = "TC kimlik no 11 haneli olmalı") String tcKimlikNo,
            @Past LocalDate dogumTarihi,
            @Pattern(regexp = "^(erkek|kadin)$", message = "cinsiyet 'erkek' veya 'kadin' olmalı") String cinsiyet,
            @Size(max = 5) String kanGrubu,
            String kronikHastaliklar,
            String alerjiler) {
    }

    public record DoktorKayitRequest(
            @NotBlank @Size(max = 50) String ad,
            @NotBlank @Size(max = 50) String soyad,
            @NotBlank @Email @Size(max = 120) String email,
            @NotBlank @Size(min = 6, max = 72, message = "Şifre 6-72 karakter olmalı") String sifre,
            @Size(max = 20) String telefon,
            @NotNull Integer uzmanlikId,
            @NotBlank @Size(max = 30) String unvan,
            @NotNull @Min(0) @Max(70) Integer deneyimYili,
            String biyografi,
            @NotNull @DecimalMin("0") BigDecimal seansUcreti) {
    }

    /** profilId: rol doktor ise doktorlar.id, hasta ise hastalar.id, admin ise null */
    public record KullaniciDto(Integer id, String ad, String soyad, String email, String telefon,
                               String rol, Boolean aktifMi, Integer profilId) {

        public static KullaniciDto from(Kullanici k, Integer profilId) {
            return new KullaniciDto(k.getId(), k.getAd(), k.getSoyad(), k.getEmail(), k.getTelefon(),
                    k.getRol().getAd(), k.getAktifMi(), profilId);
        }
    }

    public record AuthResponse(String token, KullaniciDto kullanici) {
    }
}
