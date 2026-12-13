package com.saglik.danisma.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "hastalar")
@Getter
@Setter
@NoArgsConstructor
public class Hasta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kullanici_id", unique = true)
    private Kullanici kullanici;

    @Column(name = "tc_kimlik_no", length = 11, unique = true)
    private String tcKimlikNo;

    @Column(name = "dogum_tarihi")
    private LocalDate dogumTarihi;

    private String cinsiyet;

    @Column(name = "kan_grubu")
    private String kanGrubu;

    @Column(name = "kronik_hastaliklar")
    private String kronikHastaliklar;

    private String alerjiler;
}
