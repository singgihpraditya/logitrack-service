package com.example.logitrack.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "checker_log")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CheckerLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String resi;

    @Column(name = "checkpoint_kode", nullable = false, length = 10)
    private String checkpointKode;

    @Column(nullable = false, length = 20)
    private String status; // menunggu | diproses | diteruskan | masalah

    @Column(name = "masalah_note", length = 200)
    private String masalahNote;

    @Column(name = "waktu_scan")
    private LocalDateTime waktuScan;

    @Column(name = "waktu_tiba", length = 10)
    private String waktuTiba; // HH:mm display
}
