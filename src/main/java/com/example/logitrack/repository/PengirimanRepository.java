package com.example.logitrack.repository;

import com.example.logitrack.entity.Pengiriman;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PengirimanRepository extends JpaRepository<Pengiriman, Long> {
    Optional<Pengiriman> findByResi(String resi);
    boolean existsByResi(String resi);

    long countByStatus(String status);
    List<Pengiriman> findTop10ByOrderByTanggalDesc();

    @Query("""
            SELECT p FROM Pengiriman p
            WHERE (:wilayah IS NULL OR p.wilayah = :wilayah)
            AND (:layanan IS NULL OR p.layanan = :layanan)
            AND (:status IS NULL OR p.status = :status)
            AND (:dari IS NULL OR p.tanggal >= :dari)
            AND (:sampai IS NULL OR p.tanggal <= :sampai)
            """)
    Page<Pengiriman> findWithFilters(
            @Param("wilayah") String wilayah,
            @Param("layanan") String layanan,
            @Param("status") String status,
            @Param("dari") LocalDate dari,
            @Param("sampai") LocalDate sampai,
            Pageable pageable
    );
}
