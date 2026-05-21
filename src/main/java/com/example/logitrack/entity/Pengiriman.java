package com.example.logitrack.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "pengiriman")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Pengiriman {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String resi;

    @Column(nullable = false, length = 100)
    private String pengirim;

    @Column(nullable = false, length = 100)
    private String asal;

    @Column(nullable = false, length = 100)
    private String tujuan;

    @Column(nullable = false, length = 20)
    private String wilayah; // sumatera | jawa | kalimantan | sulawesi | bali | papua

    @Column(nullable = false, length = 20)
    private String layanan; // reguler | express | kargo

    private Double berat;

    @Column(nullable = false, length = 20)
    private String status; // delivered | transit | delayed | pending

    private LocalDate tanggal;

    private Long biaya;
}
