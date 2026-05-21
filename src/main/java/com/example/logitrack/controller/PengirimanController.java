package com.example.logitrack.controller;

import com.example.logitrack.dto.request.PengirimanRequest;
import com.example.logitrack.dto.response.ApiResponse;
import com.example.logitrack.dto.response.PageResponse;
import com.example.logitrack.dto.response.PengirimanResponse;
import com.example.logitrack.service.PengirimanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pengiriman")
@RequiredArgsConstructor
@Tag(name = "Pengiriman", description = "Manajemen data pengiriman / kiriman")
@SecurityRequirement(name = "bearerAuth")
public class PengirimanController {

    private final PengirimanService pengirimanService;

    /**
     * Daftar pengiriman dengan filter wilayah, layanan, status, dan rentang tanggal.
     */
    @GetMapping
    @Operation(summary = "Daftar Pengiriman")
    public ResponseEntity<ApiResponse<PageResponse<PengirimanResponse>>> getAll(
            @Parameter(description = "jawa|sumatera|kalimantan|sulawesi|bali|papua") @RequestParam(required = false) String wilayah,
            @Parameter(description = "reguler|express|kargo") @RequestParam(required = false) String layanan,
            @Parameter(description = "delivered|transit|delayed|pending") @RequestParam(required = false) String status,
            @Parameter(description = "Tanggal dari (yyyy-MM-dd)") @RequestParam(required = false) String dari,
            @Parameter(description = "Tanggal sampai (yyyy-MM-dd)") @RequestParam(required = false) String sampai,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(ApiResponse.ok(
                pengirimanService.getAll(wilayah, layanan, status, dari, sampai, page, size)));
    }

    /**
     * Detail satu pengiriman berdasarkan nomor resi.
     */
    @GetMapping("/{resi}")
    @Operation(summary = "Detail Pengiriman by Resi")
    public ResponseEntity<ApiResponse<PengirimanResponse>> getByResi(@PathVariable String resi) {
        return ResponseEntity.ok(ApiResponse.ok(pengirimanService.getByResi(resi)));
    }

    /**
     * Buat data pengiriman baru. Hanya ADMIN.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Buat Pengiriman Baru")
    public ResponseEntity<ApiResponse<PengirimanResponse>> create(@RequestBody PengirimanRequest request) {
        PengirimanResponse created = pengirimanService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Pengiriman berhasil dibuat", created));
    }

    /**
     * Update data pengiriman (misal update status). Hanya ADMIN.
     */
    @PutMapping("/{resi}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update Pengiriman")
    public ResponseEntity<ApiResponse<PengirimanResponse>> update(
            @PathVariable String resi,
            @RequestBody PengirimanRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Pengiriman berhasil diupdate",
                pengirimanService.update(resi, request)));
    }

    /**
     * Hapus data pengiriman. Hanya ADMIN.
     */
    @DeleteMapping("/{resi}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Hapus Pengiriman")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String resi) {
        pengirimanService.delete(resi);
        return ResponseEntity.ok(ApiResponse.ok("Pengiriman '" + resi + "' berhasil dihapus", null));
    }
}
