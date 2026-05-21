package com.example.logitrack.controller;

import com.example.logitrack.dto.request.CheckerActionRequest;
import com.example.logitrack.dto.request.ScanRequest;
import com.example.logitrack.dto.response.ApiResponse;
import com.example.logitrack.dto.response.CheckerQueueResponse;
import com.example.logitrack.dto.response.CheckerStatsResponse;
import com.example.logitrack.dto.response.PageResponse;
import com.example.logitrack.service.CheckerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/checker")
@RequiredArgsConstructor
@Tag(name = "Checker", description = "Operasional petugas checker di setiap checkpoint / hub")
@SecurityRequirement(name = "bearerAuth")
public class CheckerController {

    private final CheckerService checkerService;

    /**
     * Antrian paket di sebuah checkpoint.
     * Filter opsional by status: menunggu | diproses | diteruskan | masalah
     */
    @GetMapping("/queue")
    @Operation(summary = "Antrian Paket di Checkpoint")
    public ResponseEntity<ApiResponse<PageResponse<CheckerQueueResponse>>> getQueue(
            @Parameter(description = "Kode checkpoint: smg|jkt|sby|bdg|mdn", required = true)
            @RequestParam String checkpointKode,
            @Parameter(description = "menunggu|diproses|diteruskan|masalah")
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(ApiResponse.ok(
                checkerService.getQueue(checkpointKode, status, page, size)));
    }

    /**
     * Statistik checker: jumlah paket per status di sebuah checkpoint.
     */
    @GetMapping("/stats")
    @Operation(summary = "Statistik Checkpoint")
    public ResponseEntity<ApiResponse<CheckerStatsResponse>> getStats(
            @Parameter(description = "Kode checkpoint: smg|jkt|sby|bdg|mdn", required = true)
            @RequestParam String checkpointKode) {
        return ResponseEntity.ok(ApiResponse.ok(checkerService.getStats(checkpointKode)));
    }

    /**
     * Scan paket: input nomor resi → status jadi 'diproses'.
     * Validasi bahwa resi terdaftar di sistem.
     */
    @PostMapping("/scan")
    @Operation(summary = "Scan Paket",
               description = "Scan resi paket di checkpoint. Resi harus terdaftar di sistem.")
    public ResponseEntity<ApiResponse<CheckerQueueResponse>> scan(@RequestBody ScanRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Paket berhasil discan", checkerService.scan(request)));
    }

    /**
     * Teruskan paket ke tujuan selanjutnya → status jadi 'diteruskan'.
     * Paket harus sudah discan (status = 'diproses' atau 'masalah') sebelumnya.
     */
    @PutMapping("/forward/{resi}")
    @Operation(summary = "Teruskan Paket")
    public ResponseEntity<ApiResponse<CheckerQueueResponse>> forward(
            @PathVariable String resi,
            @RequestBody CheckerActionRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Paket berhasil diteruskan",
                checkerService.forward(resi, request)));
    }

    /**
     * Tandai paket bermasalah → status jadi 'masalah'.
     */
    @PutMapping("/flag/{resi}")
    @Operation(summary = "Tandai Masalah",
               description = "Flag paket bermasalah. Sertakan masalahNote di request body.")
    public ResponseEntity<ApiResponse<CheckerQueueResponse>> flagIssue(
            @PathVariable String resi,
            @RequestBody CheckerActionRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Paket ditandai bermasalah",
                checkerService.flagIssue(resi, request)));
    }

    /**
     * Selesaikan masalah → status berubah ke 'diteruskan'.
     */
    @PutMapping("/resolve/{resi}")
    @Operation(summary = "Selesaikan Masalah")
    public ResponseEntity<ApiResponse<CheckerQueueResponse>> resolveIssue(
            @PathVariable String resi,
            @RequestBody CheckerActionRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Masalah berhasil diselesaikan",
                checkerService.resolveIssue(resi, request)));
    }
}
