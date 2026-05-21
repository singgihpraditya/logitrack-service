package com.example.logitrack.controller;

import com.example.logitrack.dto.request.ArmadaStatusRequest;
import com.example.logitrack.dto.response.ApiResponse;
import com.example.logitrack.dto.response.ArmadaResponse;
import com.example.logitrack.service.ArmadaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/armada")
@RequiredArgsConstructor
@Tag(name = "Armada", description = "Data posisi dan status armada / kendaraan")
@SecurityRequirement(name = "bearerAuth")
public class ArmadaController {

    private final ArmadaService armadaService;

    /**
     * Daftar semua armada. Filter opsional berdasarkan status.
     */
    @GetMapping
    @Operation(summary = "Daftar Armada", description = "Ambil semua armada, opsional filter by status")
    public ResponseEntity<ApiResponse<List<ArmadaResponse>>> getAll(
            @RequestParam(required = false) String status) {

        List<ArmadaResponse> result = (status != null && !status.isBlank())
                ? armadaService.getByStatus(status)
                : armadaService.getAll();

        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    /**
     * Detail satu armada berdasarkan kode (contoh: JKT-078).
     */
    @GetMapping("/{kodeArmada}")
    @Operation(summary = "Detail Armada")
    public ResponseEntity<ApiResponse<ArmadaResponse>> getByKode(@PathVariable String kodeArmada) {
        return ResponseEntity.ok(ApiResponse.ok(armadaService.getByKode(kodeArmada)));
    }

    /**
     * Update posisi atau status armada. Semua field opsional (hanya field yang diisi yang diupdate).
     * Accessible ADMIN dan USER.
     */
    @PutMapping("/{kodeArmada}/status")
    @Operation(summary = "Update Status Armada",
               description = "Update status, posisi GPS, kecepatan, muatan. Semua field opsional.")
    public ResponseEntity<ApiResponse<ArmadaResponse>> updateStatus(
            @PathVariable String kodeArmada,
            @RequestBody ArmadaStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Armada berhasil diupdate",
                armadaService.updateStatus(kodeArmada, request)));
    }
}
