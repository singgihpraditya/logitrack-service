package com.example.logitrack.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "mitra")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Mitra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "kode_mitra", nullable = false, unique = true, length = 20)
    private String kodeMitra; // MIT-001

    @Column(nullable = false, length = 100)
    private String nama;

    @Column(nullable = false, length = 20)
    private String tipe; // pengirim | penerima | agen

    @Column(nullable = false, length = 50)
    private String kota;

    @Column(nullable = false, length = 100)
    private String provinsi;

    @Column(nullable = false, length = 100)
    private String kontak;

    @Column(nullable = false, length = 20)
    private String telepon;

    @Column(nullable = false, length = 100)
    private String email;

    @Column(name = "total_kirim")
    private Integer totalKirim;

    private Double rating;

    @Column(nullable = false, length = 20)
    private String status; // aktif | tidak-aktif | terverifikasi

    private LocalDate bergabung;
}
