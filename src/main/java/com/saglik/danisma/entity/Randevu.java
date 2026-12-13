package com.saglik.danisma.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "randevular")
@Getter
@Setter
@NoArgsConstructor
public class Randevu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hasta_id")
    private Hasta hasta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doktor_id")
    private Doktor doktor;

    @Column(name = "randevu_tarihi", nullable = false)
    private LocalDate randevuTarihi;

    @Column(name = "randevu_saati", nullable = false)
    private LocalTime randevuSaati;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private RandevuDurum durum = RandevuDurum.beklemede;

    private String sikayet;

    @Column(name = "doktor_notu")
    private String doktorNotu;

    private String recete;

    @Column(name = "olusturma_tarihi", nullable = false, updatable = false)
    private LocalDateTime olusturmaTarihi;

    @PrePersist
    void olusturulurken() {
        if (olusturmaTarihi == null) olusturmaTarihi = LocalDateTime.now();
    }
}
