package com.example.logitrack.service;

import com.example.logitrack.dto.request.CheckerActionRequest;
import com.example.logitrack.dto.request.ScanRequest;
import com.example.logitrack.dto.response.CheckerQueueResponse;
import com.example.logitrack.dto.response.CheckerStatsResponse;
import com.example.logitrack.dto.response.PageResponse;
import com.example.logitrack.entity.CheckerLog;
import com.example.logitrack.entity.Checkpoint;
import com.example.logitrack.entity.Pengiriman;
import com.example.logitrack.exception.BusinessException;
import com.example.logitrack.exception.ResourceNotFoundException;
import com.example.logitrack.repository.CheckerLogRepository;
import com.example.logitrack.repository.CheckpointRepository;
import com.example.logitrack.repository.PengirimanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CheckerService {

    private final CheckerLogRepository checkerLogRepository;
    private final CheckpointRepository checkpointRepository;
    private final PengirimanRepository pengirimanRepository;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Ambil antrian paket di sebuah checkpoint dengan paginasi.
     */
    public PageResponse<CheckerQueueResponse> getQueue(String checkpointKode, String status,
                                                        int page, int size) {
        validateCheckpoint(checkpointKode);

        Page<CheckerLog> result;
        var pageable = PageRequest.of(page, size, Sort.by("waktuTiba").ascending());

        if (status != null && !status.isBlank()) {
            result = checkerLogRepository.findByCheckpointKodeAndStatus(checkpointKode, status, pageable);
        } else {
            result = checkerLogRepository.findByCheckpointKode(checkpointKode, pageable);
        }

        return PageResponse.<CheckerQueueResponse>builder()
                .content(result.getContent().stream()
                        .map(log -> toQueueResponse(log))
                        .collect(Collectors.toList()))
                .page(result.getNumber())
                .size(result.getSize())
                .totalItems(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .first(result.isFirst())
                .last(result.isLast())
                .build();
    }

    /**
     * Statistik checker per checkpoint.
     */
    public CheckerStatsResponse getStats(String checkpointKode) {
        Checkpoint cp = checkpointRepository.findByKode(checkpointKode)
                .orElseThrow(() -> new ResourceNotFoundException("Checkpoint", checkpointKode));

        return CheckerStatsResponse.builder()
                .checkpointKode(cp.getKode())
                .checkpointNama(cp.getNama())
                .antrian(checkerLogRepository.countByCheckpointKodeAndStatus(checkpointKode, "menunggu"))
                .diproses(checkerLogRepository.countByCheckpointKodeAndStatus(checkpointKode, "diproses"))
                .diteruskan(checkerLogRepository.countByCheckpointKodeAndStatus(checkpointKode, "diteruskan"))
                .masalah(checkerLogRepository.countByCheckpointKodeAndStatus(checkpointKode, "masalah"))
                .total(checkerLogRepository.findByCheckpointKode(checkpointKode,
                        PageRequest.of(0, 1)).getTotalElements())
                .build();
    }

    /**
     * Scan paket: buat CheckerLog baru dengan status 'diproses', atau update yang sudah ada.
     * Validasi bahwa resi terdaftar di sistem.
     */
    @Transactional
    public CheckerQueueResponse scan(ScanRequest request) {
        validateCheckpoint(request.getCheckpointKode());

        // Pastikan resi valid
        Pengiriman pengiriman = pengirimanRepository.findByResi(request.getResi())
                .orElseThrow(() -> new ResourceNotFoundException("Pengiriman", request.getResi()));

        // Cek apakah sudah ada log di checkpoint ini
        CheckerLog checkerLog = checkerLogRepository
                .findByResiAndCheckpointKode(request.getResi(), request.getCheckpointKode())
                .orElse(null);

        if (checkerLog != null && "diteruskan".equals(checkerLog.getStatus())) {
            throw new BusinessException("Paket '" + request.getResi() + "' sudah diteruskan dari checkpoint ini");
        }

        if (checkerLog == null) {
            checkerLog = CheckerLog.builder()
                    .resi(request.getResi())
                    .checkpointKode(request.getCheckpointKode())
                    .waktuTiba(LocalDateTime.now().format(TIME_FMT))
                    .build();
        }

        checkerLog.setStatus("diproses");
        checkerLog.setWaktuScan(LocalDateTime.now());
        checkerLog.setMasalahNote(null);

        CheckerLog saved = checkerLogRepository.save(checkerLog);
        log.info("Paket '{}' berhasil discan di checkpoint '{}'",
                request.getResi(), request.getCheckpointKode());

        return toQueueResponse(saved, pengiriman);
    }

    /**
     * Teruskan paket ke tujuan selanjutnya.
     */
    @Transactional
    public CheckerQueueResponse forward(String resi, CheckerActionRequest request) {
        CheckerLog checkerLog = findLogOrThrow(resi, request.getCheckpointKode());

        if ("menunggu".equals(checkerLog.getStatus())) {
            throw new BusinessException("Paket harus discan terlebih dahulu sebelum diteruskan");
        }
        if ("diteruskan".equals(checkerLog.getStatus())) {
            throw new BusinessException("Paket '" + resi + "' sudah diteruskan sebelumnya");
        }

        checkerLog.setStatus("diteruskan");
        checkerLog.setMasalahNote(null);

        CheckerLog saved = checkerLogRepository.save(checkerLog);
        log.info("Paket '{}' diteruskan dari checkpoint '{}'", resi, request.getCheckpointKode());
        return toQueueResponse(saved);
    }

    /**
     * Tandai paket bermasalah.
     */
    @Transactional
    public CheckerQueueResponse flagIssue(String resi, CheckerActionRequest request) {
        CheckerLog checkerLog = findLogOrThrow(resi, request.getCheckpointKode());

        if ("diteruskan".equals(checkerLog.getStatus())) {
            throw new BusinessException("Paket sudah diteruskan, tidak bisa ditandai bermasalah");
        }

        checkerLog.setStatus("masalah");
        checkerLog.setMasalahNote(request.getMasalahNote());

        CheckerLog saved = checkerLogRepository.save(checkerLog);
        log.info("Paket '{}' ditandai bermasalah di checkpoint '{}': {}",
                resi, request.getCheckpointKode(), request.getMasalahNote());
        return toQueueResponse(saved);
    }

    /**
     * Selesaikan masalah paket -> ubah status ke 'diteruskan'.
     */
    @Transactional
    public CheckerQueueResponse resolveIssue(String resi, CheckerActionRequest request) {
        CheckerLog checkerLog = findLogOrThrow(resi, request.getCheckpointKode());

        if (!"masalah".equals(checkerLog.getStatus())) {
            throw new BusinessException("Paket '" + resi + "' tidak dalam status bermasalah");
        }

        checkerLog.setStatus("diteruskan");
        checkerLog.setMasalahNote(null);

        CheckerLog saved = checkerLogRepository.save(checkerLog);
        log.info("Masalah pada paket '{}' di checkpoint '{}' berhasil diselesaikan",
                resi, request.getCheckpointKode());
        return toQueueResponse(saved);
    }

    // ─── Private Helpers ────────────────────────────────────
    private void validateCheckpoint(String kode) {
        if (!checkpointRepository.existsByKode(kode)) {
            throw new ResourceNotFoundException("Checkpoint", kode);
        }
    }

    private CheckerLog findLogOrThrow(String resi, String checkpointKode) {
        return checkerLogRepository.findByResiAndCheckpointKode(resi, checkpointKode)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "CheckerLog untuk resi '" + resi + "' di checkpoint", checkpointKode));
    }

    private CheckerQueueResponse toQueueResponse(CheckerLog cl) {
        // Lookup pengiriman untuk detail tambahan
        Pengiriman p = pengirimanRepository.findByResi(cl.getResi()).orElse(null);
        return toQueueResponse(cl, p);
    }

    private CheckerQueueResponse toQueueResponse(CheckerLog cl, Pengiriman p) {
        return CheckerQueueResponse.builder()
                .id(cl.getId())
                .resi(cl.getResi())
                .checkpointKode(cl.getCheckpointKode())
                .pengirim(p != null ? p.getPengirim() : "-")
                .asal(p != null ? p.getAsal() : "-")
                .tujuan(p != null ? p.getTujuan() : "-")
                .berat(p != null ? p.getBerat() : null)
                .status(cl.getStatus())
                .masalahNote(cl.getMasalahNote())
                .waktuTiba(cl.getWaktuTiba())
                .build();
    }
}
