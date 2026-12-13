package com.saglik.danisma.repository;

import com.saglik.danisma.entity.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Integer> {

    Optional<Rol> findByAd(String ad);
}
