package com.example.logitrack.exception;

/**
 * Dilempar untuk pelanggaran aturan bisnis (HTTP 400).
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
