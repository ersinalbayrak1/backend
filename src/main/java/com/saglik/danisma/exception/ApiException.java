package com.saglik.danisma.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/** Servislerden fırlatılan, HTTP durum kodu taşıyan iş kuralı hatası. */
@Getter
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String mesaj) {
        super(mesaj);
        this.status = status;
    }

    public static ApiException badRequest(String mesaj) {
        return new ApiException(HttpStatus.BAD_REQUEST, mesaj);
    }

    public static ApiException unauthorized(String mesaj) {
        return new ApiException(HttpStatus.UNAUTHORIZED, mesaj);
    }

    public static ApiException forbidden(String mesaj) {
        return new ApiException(HttpStatus.FORBIDDEN, mesaj);
    }

    public static ApiException notFound(String mesaj) {
        return new ApiException(HttpStatus.NOT_FOUND, mesaj);
    }

    public static ApiException conflict(String mesaj) {
        return new ApiException(HttpStatus.CONFLICT, mesaj);
    }
}
