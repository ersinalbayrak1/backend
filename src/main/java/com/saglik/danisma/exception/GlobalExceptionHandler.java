package com.saglik.danisma.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** Tüm hataları aynı JSON formatında döndürür: { durum, hata, alanlar, zaman } */
@RestControllerAdvice
public class GlobalExceptionHandler {

    public record HataYaniti(int durum, String hata, Map<String, String> alanlar, LocalDateTime zaman) {
    }

    private static ResponseEntity<HataYaniti> yanit(HttpStatus status, String mesaj, Map<String, String> alanlar) {
        return ResponseEntity.status(status)
                .body(new HataYaniti(status.value(), mesaj, alanlar, LocalDateTime.now()));
    }

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<HataYaniti> api(ApiException e) {
        return yanit(e.getStatus(), e.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<HataYaniti> dogrulama(MethodArgumentNotValidException e) {
        Map<String, String> alanlar = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> alanlar.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return yanit(HttpStatus.BAD_REQUEST, "Gönderilen bilgiler geçersiz", alanlar);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<HataYaniti> okunamadi(Exception e) {
        return yanit(HttpStatus.BAD_REQUEST, "İstek okunamadı, JSON / parametre formatını kontrol edin", null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<HataYaniti> butunluk(DataIntegrityViolationException e) {
        return yanit(HttpStatus.CONFLICT, "Kayıt veritabanı kurallarına aykırı (tekrar eden veya bağlı kayıt)", null);
    }
}
