package com.saglik.danisma.repository;

import com.saglik.danisma.entity.Randevu;
import com.saglik.danisma.entity.RandevuDurum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface RandevuRepository extends JpaRepository<Randevu, Integer> {

    List<Randevu> findByHastaIdOrderByRandevuTarihiDescRandevuSaatiDesc(Integer hastaId);

    List<Randevu> findByDoktorIdOrderByRandevuTarihiDescRandevuSaatiDesc(Integer doktorId);

    List<Randevu> findAllByOrderByRandevuTarihiDescRandevuSaatiDesc();

    /** Doktorun o gün/saatte iptal edilmemiş randevusu var mı? */
    boolean existsByDoktorIdAndRandevuTarihiAndRandevuSaatiAndDurumNot(
            Integer doktorId, LocalDate tarih, LocalTime saat, RandevuDurum durum);

    /** Doktorun belirli bir gündeki dolu saatleri */
    List<Randevu> findByDoktorIdAndRandevuTarihiAndDurumNotOrderByRandevuSaatiAsc(
            Integer doktorId, LocalDate tarih, RandevuDurum durum);
}
