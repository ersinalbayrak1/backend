package com.saglik.danisma.repository;

import com.saglik.danisma.entity.UzmanlikAlani;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UzmanlikRepository extends JpaRepository<UzmanlikAlani, Integer> {

    List<UzmanlikAlani> findAllByOrderByAdAsc();

    boolean existsByAdIgnoreCase(String ad);
}
