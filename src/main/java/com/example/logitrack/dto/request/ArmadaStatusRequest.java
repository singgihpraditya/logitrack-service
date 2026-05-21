package com.example.logitrack.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class ArmadaStatusRequest {

    private String status;      // aktif | idle | perawatan
    private Double latitude;
    private Double longitude;
    private Integer kecepatan;
    private String muatan;
    private String tujuan;
}
