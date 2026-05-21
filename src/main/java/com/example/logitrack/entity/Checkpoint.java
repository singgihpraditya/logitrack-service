package com.example.logitrack.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "checkpoint")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Checkpoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String kode; // smg, jkt, sby, bdg, mdn

    @Column(nullable = false, length = 100)
    private String nama;

    @Column(nullable = false, length = 100)
    private String lokasi;

    @Column(nullable = false, length = 100)
    private String petugas;

    @Column(name = "is_active")
    private Boolean isActive;
}
