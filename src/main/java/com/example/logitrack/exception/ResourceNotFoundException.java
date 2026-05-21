package com.example.logitrack.exception;

/**
 * Dilempar saat resource yang dicari tidak ditemukan (HTTP 404).
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, String identifier) {
        super(resource + " dengan identifier '" + identifier + "' tidak ditemukan");
    }
}
