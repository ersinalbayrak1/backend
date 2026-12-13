package com.saglik.danisma.repository;

import com.saglik.danisma.entity.Hasta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HastaRepository extends JpaRepository<Hasta, Integer> {

    Optional<Hasta> findByKullaniciId(Integer kullaniciId);

    boolean existsByTcKimlikNo(String tcKimlikNo);
}
