package com.example.logitrack.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "armada")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Armada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "kode_armada", nullable = false, unique = true, length = 20)
    private String kodeArmada; // JKT-078

    @Column(nullable = false, length = 100)
    private String driver;

    @Column(length = 200)
    private String muatan;

    private Integer kapasitas; // kg

    @Column(nullable = false, length = 20)
    private String status; // aktif | idle | perawatan

    private Double latitude;
    private Double longitude;
    private Integer kecepatan; // km/h

    @Column(length = 100)
    private String tujuan;
}
