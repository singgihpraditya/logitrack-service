package com.example.logitrack.repository;

import com.example.logitrack.entity.Checkpoint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CheckpointRepository extends JpaRepository<Checkpoint, Long> {
    Optional<Checkpoint> findByKode(String kode);
    boolean existsByKode(String kode);
}
