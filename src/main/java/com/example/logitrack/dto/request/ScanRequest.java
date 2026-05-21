package com.example.logitrack.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class ScanRequest {

    private String resi;
    private String checkpointKode; // smg | jkt | sby | bdg | mdn
}
