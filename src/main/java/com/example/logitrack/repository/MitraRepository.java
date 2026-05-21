package com.example.logitrack.repository;

import com.example.logitrack.entity.Mitra;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MitraRepository extends JpaRepository<Mitra, Long> {
    Optional<Mitra> findByKodeMitra(String kodeMitra);
    boolean existsByKodeMitra(String kodeMitra);

    @Query("""
            SELECT m FROM Mitra m
            WHERE (:search IS NULL OR LOWER(m.nama) LIKE LOWER(CONCAT('%',:search,'%'))
                   OR LOWER(m.kota) LIKE LOWER(CONCAT('%',:search,'%'))
                   OR LOWER(m.kodeMitra) LIKE LOWER(CONCAT('%',:search,'%')))
            AND (:tipe IS NULL OR m.tipe = :tipe)
            AND (:status IS NULL OR m.status = :status)
            AND (:provinsi IS NULL OR m.provinsi = :provinsi)
            """)
    Page<Mitra> findWithFilters(
            @Param("search") String search,
            @Param("tipe") String tipe,
            @Param("status") String status,
            @Param("provinsi") String provinsi,
            Pageable pageable
    );
}
