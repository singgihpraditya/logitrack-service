package com.example.logitrack.repository;

import com.example.logitrack.entity.Armada;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ArmadaRepository extends JpaRepository<Armada, Long> {
    Optional<Armada> findByKodeArmada(String kodeArmada);
    boolean existsByKodeArmada(String kodeArmada);
    List<Armada> findByStatus(String status);
    long countByStatus(String status);
}
