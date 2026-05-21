package com.example.logitrack.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class MitraRequest {

    private String kodeMitra;
    private String nama;
    private String tipe;       // pengirim | penerima | agen
    private String kota;
    private String provinsi;
    private String kontak;
    private String telepon;
    private String email;
    private Integer totalKirim;
    private Double rating;
    private String status;     // aktif | tidak-aktif | terverifikasi
    private LocalDate bergabung;
}
