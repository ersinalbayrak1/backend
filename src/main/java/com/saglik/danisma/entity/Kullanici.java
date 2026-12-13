package com.saglik.danisma.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "kullanicilar")
@Getter
@Setter
@NoArgsConstructor
public class Kullanici {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "rol_id")
    private Rol rol;

    @Column(nullable = false, length = 50)
    private String ad;

    @Column(nullable = false, length = 50)
    private String soyad;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(name = "sifre_hash", nullable = false)
    private String sifreHash;

    private String telefon;

    @Column(name = "aktif_mi", nullable = false)
    private Boolean aktifMi = true;

    @Column(name = "olusturma_tarihi", nullable = false, updatable = false)
    private LocalDateTime olusturmaTarihi;

    @PrePersist
    void olusturulurken() {
        if (olusturmaTarihi == null) olusturmaTarihi = LocalDateTime.now();
        if (aktifMi == null) aktifMi = true;
    }

    public String getAdSoyad() {
        return ad + " " + soyad;
    }
}
