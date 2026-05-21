package com.example.logitrack.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class MitraResponse {

    private final Long id;
    private final String kodeMitra;
    private final String nama;
    private final String tipe;
    private final String kota;
    private final String provinsi;
    private final String kontak;
    private final String telepon;
    private final String email;
    private final Integer totalKirim;
    private final Double rating;
    private final String status;
    private final LocalDate bergabung;
}
