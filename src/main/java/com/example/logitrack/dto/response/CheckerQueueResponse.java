package com.example.logitrack.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CheckerQueueResponse {

    private final Long id;
    private final String resi;
    private final String checkpointKode;
    private final String pengirim;
    private final String asal;
    private final String tujuan;
    private final Double berat;
    private final String status;
    private final String masalahNote;
    private final String waktuTiba;
}
