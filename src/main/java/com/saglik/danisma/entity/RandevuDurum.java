package com.saglik.danisma.entity;

/**
 * Veritabanındaki randevular.durum kolonunun alabileceği değerler.
 * İsimler veritabanındaki değerlerle birebir aynı olmalı (CHECK kısıtı).
 */
public enum RandevuDurum {
    beklemede,
    onaylandi,
    tamamlandi,
    iptal
}
