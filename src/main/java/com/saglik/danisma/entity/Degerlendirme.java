package com.saglik.danisma.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "degerlendirmeler")
@Getter
@Setter
@NoArgsConstructor
public class Degerlendirme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "randevu_id", unique = true)
    private Randevu randevu;

    @Column(nullable = false)
    private Integer puan;

    private String yorum;

    @Column(name = "olusturma_tarihi", nullable = false, updatable = false)
    private LocalDateTime olusturmaTarihi;

    @PrePersist
    void olusturulurken() {
        if (olusturmaTarihi == null) olusturmaTarihi = LocalDateTime.now();
    }
}
