package com.example.logitrack.service;

import com.example.logitrack.dto.request.MitraRequest;
import com.example.logitrack.dto.response.MitraResponse;
import com.example.logitrack.dto.response.PageResponse;
import com.example.logitrack.entity.Mitra;
import com.example.logitrack.exception.BusinessException;
import com.example.logitrack.exception.ResourceNotFoundException;
import com.example.logitrack.repository.MitraRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MitraService {

    private final MitraRepository mitraRepository;

    /**
     * Ambil daftar mitra dengan filter dan paginasi.
     */
    public PageResponse<MitraResponse> getAll(String search, String tipe, String status,
                                               String provinsi, int page, int size) {
        // Konversi null/empty string ke null agar JPQL query berjalan benar
        String searchParam   = (search   != null && !search.isBlank())   ? search.trim()   : null;
        String tipeParam     = (tipe     != null && !tipe.isBlank())     ? tipe.trim()     : null;
        String statusParam   = (status   != null && !status.isBlank())   ? status.trim()   : null;
        String provinsiParam = (provinsi != null && !provinsi.isBlank()) ? provinsi.trim() : null;

        Pageable pageable = PageRequest.of(page, size, Sort.by("nama").ascending());
        Page<Mitra> resultPage = mitraRepository.findWithFilters(
                searchParam, tipeParam, statusParam, provinsiParam, pageable);

        return PageResponse.<MitraResponse>builder()
                .content(resultPage.getContent().stream().map(this::toResponse).collect(Collectors.toList()))
                .page(resultPage.getNumber())
                .size(resultPage.getSize())
                .totalItems(resultPage.getTotalElements())
                .totalPages(resultPage.getTotalPages())
                .first(resultPage.isFirst())
                .last(resultPage.isLast())
                .build();
    }

    /**
     * Ambil detail mitra berdasarkan kode MIT-xxx.
     */
    public MitraResponse getByKode(String kodeMitra) {
        Mitra mitra = mitraRepository.findByKodeMitra(kodeMitra)
                .orElseThrow(() -> new ResourceNotFoundException("Mitra", kodeMitra));
        return toResponse(mitra);
    }

    /**
     * Buat mitra baru.
     */
    @Transactional
    public MitraResponse create(MitraRequest request) {
        if (mitraRepository.existsByKodeMitra(request.getKodeMitra())) {
            throw new BusinessException("Kode mitra '" + request.getKodeMitra() + "' sudah digunakan");
        }

        Mitra mitra = Mitra.builder()
                .kodeMitra(request.getKodeMitra())
                .nama(request.getNama())
                .tipe(request.getTipe())
                .kota(request.getKota())
                .provinsi(request.getProvinsi())
                .kontak(request.getKontak())
                .telepon(request.getTelepon())
                .email(request.getEmail())
                .totalKirim(request.getTotalKirim() != null ? request.getTotalKirim() : 0)
                .rating(request.getRating() != null ? request.getRating() : 0.0)
                .status(request.getStatus())
                .bergabung(request.getBergabung())
                .build();

        Mitra saved = mitraRepository.save(mitra);
        log.info("Mitra baru dibuat: {}", saved.getKodeMitra());
        return toResponse(saved);
    }

    /**
     * Update data mitra yang ada.
     */
    @Transactional
    public MitraResponse update(String kodeMitra, MitraRequest request) {
        Mitra mitra = mitraRepository.findByKodeMitra(kodeMitra)
                .orElseThrow(() -> new ResourceNotFoundException("Mitra", kodeMitra));

        mitra.setNama(request.getNama());
        mitra.setTipe(request.getTipe());
        mitra.setKota(request.getKota());
        mitra.setProvinsi(request.getProvinsi());
        mitra.setKontak(request.getKontak());
        mitra.setTelepon(request.getTelepon());
        mitra.setEmail(request.getEmail());
        mitra.setTotalKirim(request.getTotalKirim());
        mitra.setRating(request.getRating());
        mitra.setStatus(request.getStatus());
        mitra.setBergabung(request.getBergabung());

        Mitra saved = mitraRepository.save(mitra);
        log.info("Mitra '{}' berhasil diupdate", kodeMitra);
        return toResponse(saved);
    }

    /**
     * Hapus mitra berdasarkan kode.
     */
    @Transactional
    public void delete(String kodeMitra) {
        Mitra mitra = mitraRepository.findByKodeMitra(kodeMitra)
                .orElseThrow(() -> new ResourceNotFoundException("Mitra", kodeMitra));
        mitraRepository.delete(mitra);
        log.info("Mitra '{}' berhasil dihapus", kodeMitra);
    }

    // ─── Mapper ─────────────────────────────────────────────
    private MitraResponse toResponse(Mitra m) {
        return MitraResponse.builder()
                .id(m.getId())
                .kodeMitra(m.getKodeMitra())
                .nama(m.getNama())
                .tipe(m.getTipe())
                .kota(m.getKota())
                .provinsi(m.getProvinsi())
                .kontak(m.getKontak())
                .telepon(m.getTelepon())
                .email(m.getEmail())
                .totalKirim(m.getTotalKirim())
                .rating(m.getRating())
                .status(m.getStatus())
                .bergabung(m.getBergabung())
                .build();
    }
}
