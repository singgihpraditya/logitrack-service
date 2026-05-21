package com.example.logitrack.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CheckerStatsResponse {

    private final String checkpointKode;
    private final String checkpointNama;
    private final long antrian;
    private final long diproses;
    private final long diteruskan;
    private final long masalah;
    private final long total;
}
