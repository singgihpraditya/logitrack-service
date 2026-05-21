package com.example.logitrack.service;

import com.example.logitrack.dto.request.PengirimanRequest;
import com.example.logitrack.dto.response.PageResponse;
import com.example.logitrack.dto.response.PengirimanResponse;
import com.example.logitrack.entity.Pengiriman;
import com.example.logitrack.exception.BusinessException;
import com.example.logitrack.exception.ResourceNotFoundException;
import com.example.logitrack.repository.PengirimanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PengirimanService {

    private final PengirimanRepository pengirimanRepository;

    public PageResponse<PengirimanResponse> getAll(String wilayah, String layanan, String status,
                                                    String dari, String sampai, int page, int size) {
        LocalDate dariDate   = (dari   != null && !dari.isBlank())   ? LocalDate.parse(dari)   : null;
        LocalDate sampaiDate = (sampai != null && !sampai.isBlank()) ? LocalDate.parse(sampai) : null;

        String wilayahParam  = (wilayah != null && !wilayah.isBlank()) ? wilayah.trim() : null;
        String layananParam  = (layanan != null && !layanan.isBlank()) ? layanan.trim() : null;
        String statusParam   = (status  != null && !status.isBlank())  ? status.trim()  : null;

        Pageable pageable = PageRequest.of(page, size, Sort.by("tanggal").descending());
        Page<Pengiriman> result = pengirimanRepository.findWithFilters(
                wilayahParam, layananParam, statusParam, dariDate, sampaiDate, pageable);

        return PageResponse.<PengirimanResponse>builder()
                .content(result.getContent().stream().map(this::toResponse).collect(Collectors.toList()))
                .page(result.getNumber())
                .size(result.getSize())
                .totalItems(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .first(result.isFirst())
                .last(result.isLast())
                .build();
    }

    public PengirimanResponse getByResi(String resi) {
        return toResponse(findOrThrow(resi));
    }

    @Transactional
    public PengirimanResponse create(PengirimanRequest request) {
        if (pengirimanRepository.existsByResi(request.getResi())) {
            throw new BusinessException("Resi '" + request.getResi() + "' sudah terdaftar");
        }

        Pengiriman p = Pengiriman.builder()
                .resi(request.getResi())
                .pengirim(request.getPengirim())
                .asal(request.getAsal())
                .tujuan(request.getTujuan())
                .wilayah(request.getWilayah())
                .layanan(request.getLayanan())
                .berat(request.getBerat())
                .status(request.getStatus() != null ? request.getStatus() : "pending")
                .tanggal(request.getTanggal() != null ? request.getTanggal() : LocalDate.now())
                .biaya(request.getBiaya())
                .build();

        Pengiriman saved = pengirimanRepository.save(p);
        log.info("Pengiriman baru dibuat: {}", saved.getResi());
        return toResponse(saved);
    }

    @Transactional
    public PengirimanResponse update(String resi, PengirimanRequest request) {
        Pengiriman p = findOrThrow(resi);

        p.setPengirim(request.getPengirim());
        p.setAsal(request.getAsal());
        p.setTujuan(request.getTujuan());
        p.setWilayah(request.getWilayah());
        p.setLayanan(request.getLayanan());
        p.setBerat(request.getBerat());
        p.setStatus(request.getStatus());
        p.setTanggal(request.getTanggal());
        p.setBiaya(request.getBiaya());

        Pengiriman saved = pengirimanRepository.save(p);
        log.info("Pengiriman '{}' berhasil diupdate dengan status '{}'", resi, saved.getStatus());
        return toResponse(saved);
    }

    @Transactional
    public void delete(String resi) {
        Pengiriman p = findOrThrow(resi);
        pengirimanRepository.delete(p);
        log.info("Pengiriman '{}' berhasil dihapus", resi);
    }

    // ─── Helpers ────────────────────────────────────────────
    private Pengiriman findOrThrow(String resi) {
        return pengirimanRepository.findByResi(resi)
                .orElseThrow(() -> new ResourceNotFoundException("Pengiriman", resi));
    }

    private PengirimanResponse toResponse(Pengiriman p) {
        return PengirimanResponse.builder()
                .id(p.getId())
                .resi(p.getResi())
                .pengirim(p.getPengirim())
                .asal(p.getAsal())
                .tujuan(p.getTujuan())
                .wilayah(p.getWilayah())
                .layanan(p.getLayanan())
                .berat(p.getBerat())
                .status(p.getStatus())
                .tanggal(p.getTanggal())
                .biaya(p.getBiaya())
                .build();
    }
}
