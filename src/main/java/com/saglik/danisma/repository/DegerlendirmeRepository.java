package com.saglik.danisma.repository;

import com.saglik.danisma.entity.Degerlendirme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface DegerlendirmeRepository extends JpaRepository<Degerlendirme, Integer> {

    boolean existsByRandevuId(Integer randevuId);

    List<Degerlendirme> findByRandevuDoktorIdOrderByOlusturmaTarihiDesc(Integer doktorId);

    /** Her doktor için [doktorId, ortalama puan, değerlendirme sayısı] */
    @Query("""
            select r.doktor.id, avg(d.puan), count(d)
            from Degerlendirme d join d.randevu r
            group by r.doktor.id
            """)
    List<Object[]> doktorPuanOzetleri();

    /** Verilen randevular için [randevuId, puan] */
    @Query("select d.randevu.id, d.puan from Degerlendirme d where d.randevu.id in :randevuIdleri")
    List<Object[]> randevuPuanlari(@Param("randevuIdleri") Collection<Integer> randevuIdleri);
}
