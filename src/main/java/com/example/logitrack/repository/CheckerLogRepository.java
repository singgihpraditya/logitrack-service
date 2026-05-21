package com.example.logitrack.repository;

import com.example.logitrack.entity.CheckerLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CheckerLogRepository extends JpaRepository<CheckerLog, Long> {
    Page<CheckerLog> findByCheckpointKode(String checkpointKode, Pageable pageable);
    Page<CheckerLog> findByCheckpointKodeAndStatus(String checkpointKode, String status, Pageable pageable);
    Optional<CheckerLog> findByResiAndCheckpointKode(String resi, String checkpointKode);
    long countByCheckpointKodeAndStatus(String checkpointKode, String status);
}
