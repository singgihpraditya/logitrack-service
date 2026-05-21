package com.example.logitrack.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class PengirimanResponse {

    private final Long id;
    private final String resi;
    private final String pengirim;
    private final String asal;
    private final String tujuan;
    private final String wilayah;
    private final String layanan;
    private final Double berat;
    private final String status;
    private final LocalDate tanggal;
    private final Long biaya;
}
