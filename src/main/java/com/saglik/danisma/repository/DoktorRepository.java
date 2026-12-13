package com.saglik.danisma.repository;

import com.saglik.danisma.entity.Doktor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DoktorRepository extends JpaRepository<Doktor, Integer> {

    Optional<Doktor> findByKullaniciId(Integer kullaniciId);

    List<Doktor> findByOnaylandiMiTrueOrderByIdAsc();

    List<Doktor> findByOnaylandiMiTrueAndUzmanlikIdOrderByIdAsc(Integer uzmanlikId);

    List<Doktor> findByOnaylandiMiFalseOrderByIdAsc();

    boolean existsByUzmanlikId(Integer uzmanlikId);
}
