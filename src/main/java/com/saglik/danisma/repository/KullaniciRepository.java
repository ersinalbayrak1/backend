package com.saglik.danisma.repository;

import com.saglik.danisma.entity.Kullanici;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface KullaniciRepository extends JpaRepository<Kullanici, Integer> {

    Optional<Kullanici> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByIdAndAktifMiTrue(Integer id);
}
