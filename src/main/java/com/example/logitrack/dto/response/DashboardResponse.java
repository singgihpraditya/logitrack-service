package com.example.logitrack.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class DashboardResponse {

    // KPI Cards
    private final long totalPengiriman;
    private final long berhasilTerkirim;
    private final long dalamPerjalanan;
    private final long terlambat;
    private final long pending;

    // Armada summary
    private final long armadaAktif;
    private final long armadaIdle;
    private final long armadaPerawatan;

    // 10 pengiriman terbaru
    private final List<PengirimanResponse> pengirimanTerbaru;
}
