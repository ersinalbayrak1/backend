package com.saglik.danisma.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "uzmanlik_alanlari")
@Getter
@Setter
@NoArgsConstructor
public class UzmanlikAlani {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 100)
    private String ad;
}
