package com.example.logitrack.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class PengirimanRequest {

    private String resi;
    private String pengirim;
    private String asal;
    private String tujuan;
    private String wilayah;    // sumatera | jawa | kalimantan | sulawesi | bali | papua
    private String layanan;    // reguler | express | kargo
    private Double berat;
    private String status;     // delivered | transit | delayed | pending
    private LocalDate tanggal;
    private Long biaya;
}
