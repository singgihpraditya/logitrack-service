package com.example.logitrack.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ArmadaResponse {

    private final Long id;
    private final String kodeArmada;
    private final String driver;
    private final String muatan;
    private final Integer kapasitas;
    private final String status;
    private final Double latitude;
    private final Double longitude;
    private final Integer kecepatan;
    private final String tujuan;
}
