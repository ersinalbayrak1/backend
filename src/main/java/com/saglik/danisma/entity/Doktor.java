package com.saglik.danisma.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "doktorlar")
@Getter
@Setter
@NoArgsConstructor
public class Doktor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kullanici_id", unique = true)
    private Kullanici kullanici;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uzmanlik_id")
    private UzmanlikAlani uzmanlik;

    @Column(nullable = false, length = 30)
    private String unvan;

    @Column(name = "deneyim_yili", nullable = false)
    private Integer deneyimYili = 0;

    private String biyografi;

    @Column(name = "seans_ucreti", nullable = false, precision = 10, scale = 2)
    private BigDecimal seansUcreti;

    @Column(name = "onaylandi_mi", nullable = false)
    private Boolean onaylandiMi = false;
}
