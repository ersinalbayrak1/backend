package com.saglik.danisma.service;

import com.saglik.danisma.dto.AuthDtos.*;
import com.saglik.danisma.entity.*;
import com.saglik.danisma.exception.ApiException;
import com.saglik.danisma.repository.*;
import com.saglik.danisma.security.AuthUser;
import com.saglik.danisma.security.JwtService;
import com.saglik.danisma.security.Roller;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final KullaniciRepository kullaniciRepository;
    private final RolRepository rolRepository;
    private final HastaRepository hastaRepository;
    private final DoktorRepository doktorRepository;
    private final UzmanlikRepository uzmanlikRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /** Hasta kaydı: kullanıcı + hasta profili oluşturur, token döner. */
    @Transactional
    public AuthResponse hastaKayit(HastaKayitRequest r) {
        if (r.tcKimlikNo() != null && hastaRepository.existsByTcKimlikNo(r.tcKimlikNo())) {
            throw ApiException.conflict("Bu TC kimlik numarası zaten kayıtlı");
        }
        Kullanici k = yeniKullanici(Roller.HASTA, r.ad(), r.soyad(), r.email(), r.sifre(), r.telefon());

        Hasta h = new Hasta();
        h.setKullanici(k);
        h.setTcKimlikNo(r.tcKimlikNo());
        h.setDogumTarihi(r.dogumTarihi());
        h.setCinsiyet(r.cinsiyet());
        h.setKanGrubu(r.kanGrubu());
        h.setKronikHastaliklar(r.kronikHastaliklar());
        h.setAlerjiler(r.alerjiler());
        hastaRepository.save(h);

        return yanit(k, h.getId());
    }

    /** Doktor başvurusu: hesap oluşur ama admin onaylayana kadar doktor listesinde görünmez. */
    @Transactional
    public AuthResponse doktorKayit(DoktorKayitRequest r) {
        UzmanlikAlani uzmanlik = uzmanlikRepository.findById(r.uzmanlikId())
                .orElseThrow(() -> ApiException.badRequest("Uzmanlık alanı bulunamadı"));
        Kullanici k = yeniKullanici(Roller.DOKTOR, r.ad(), r.soyad(), r.email(), r.sifre(), r.telefon());

        Doktor d = new Doktor();
        d.setKullanici(k);
        d.setUzmanlik(uzmanlik);
        d.setUnvan(r.unvan());
        d.setDeneyimYili(r.deneyimYili());
        d.setBiyografi(r.biyografi());
        d.setSeansUcreti(r.seansUcreti());
        d.setOnaylandiMi(false);
        doktorRepository.save(d);

        return yanit(k, d.getId());
    }

    @Transactional(readOnly = true)
    public AuthResponse giris(LoginRequest r) {
        Kullanici k = kullaniciRepository.findByEmail(normalize(r.email()))
                .filter(x -> passwordEncoder.matches(r.sifre(), x.getSifreHash()))
                .orElseThrow(() -> ApiException.unauthorized("E-posta veya şifre hatalı"));
        if (!Boolean.TRUE.equals(k.getAktifMi())) {
            throw ApiException.forbidden("Hesabınız pasif durumda, yönetici ile iletişime geçin");
        }
        return yanit(k, profilId(k));
    }

    @Transactional(readOnly = true)
    public KullaniciDto ben(AuthUser u) {
        Kullanici k = kullaniciRepository.findById(u.id())
                .orElseThrow(() -> ApiException.notFound("Kullanıcı bulunamadı"));
        return KullaniciDto.from(k, profilId(k));
    }

    // ------------------------------------------------------------------

    private Kullanici yeniKullanici(String rolAdi, String ad, String soyad, String email, String sifre, String telefon) {
        String normalEmail = normalize(email);
        if (kullaniciRepository.existsByEmail(normalEmail)) {
            throw ApiException.conflict("Bu e-posta adresi zaten kayıtlı");
        }
        Rol rol = rolRepository.findByAd(rolAdi)
                .orElseThrow(() -> new IllegalStateException("Rol bulunamadı: " + rolAdi));

        Kullanici k = new Kullanici();
        k.setRol(rol);
        k.setAd(ad.trim());
        k.setSoyad(soyad.trim());
        k.setEmail(normalEmail);
        k.setSifreHash(passwordEncoder.encode(sifre));
        k.setTelefon(telefon);
        k.setAktifMi(true);
        return kullaniciRepository.save(k);
    }

    private Integer profilId(Kullanici k) {
        return switch (k.getRol().getAd()) {
            case Roller.DOKTOR -> doktorRepository.findByKullaniciId(k.getId()).map(Doktor::getId).orElse(null);
            case Roller.HASTA -> hastaRepository.findByKullaniciId(k.getId()).map(Hasta::getId).orElse(null);
            default -> null;
        };
    }

    private AuthResponse yanit(Kullanici k, Integer profilId) {
        return new AuthResponse(jwtService.uret(k), KullaniciDto.from(k, profilId));
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
