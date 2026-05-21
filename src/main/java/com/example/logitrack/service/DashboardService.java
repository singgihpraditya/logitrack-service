package com.example.logitrack.service;

import com.example.logitrack.dto.response.DashboardResponse;
import com.example.logitrack.dto.response.PengirimanResponse;
import com.example.logitrack.entity.Pengiriman;
import com.example.logitrack.repository.ArmadaRepository;
import com.example.logitrack.repository.PengirimanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final PengirimanRepository pengirimanRepository;
    private final ArmadaRepository armadaRepository;

    /**
     * Ambil data ringkasan KPI untuk dashboard utama.
     */
    public DashboardResponse getSummary() {
        long total      = pengirimanRepository.count();
        long delivered  = pengirimanRepository.countByStatus("delivered");
        long transit    = pengirimanRepository.countByStatus("transit");
        long delayed    = pengirimanRepository.countByStatus("delayed");
        long pending    = pengirimanRepository.countByStatus("pending");

        long armadaAktif     = armadaRepository.countByStatus("aktif");
        long armadaIdle      = armadaRepository.countByStatus("idle");
        long armadaPerawatan = armadaRepository.countByStatus("perawatan");

        List<PengirimanResponse> terbaru = pengirimanRepository
                .findTop10ByOrderByTanggalDesc()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        log.debug("Dashboard summary: total={}, delivered={}, transit={}, delayed={}",
                total, delivered, transit, delayed);

        return DashboardResponse.builder()
                .totalPengiriman(total)
                .berhasilTerkirim(delivered)
                .dalamPerjalanan(transit)
                .terlambat(delayed)
                .pending(pending)
                .armadaAktif(armadaAktif)
                .armadaIdle(armadaIdle)
                .armadaPerawatan(armadaPerawatan)
                .pengirimanTerbaru(terbaru)
                .build();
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
