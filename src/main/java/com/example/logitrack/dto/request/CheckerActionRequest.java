package com.example.logitrack.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CheckerActionRequest {

    private String checkpointKode;
    private String masalahNote;     // diisi saat action = masalah
}
