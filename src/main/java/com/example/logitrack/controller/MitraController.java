package com.example.logitrack.controller;

import com.example.logitrack.dto.request.MitraRequest;
import com.example.logitrack.dto.response.ApiResponse;
import com.example.logitrack.dto.response.MitraResponse;
import com.example.logitrack.dto.response.PageResponse;
import com.example.logitrack.service.MitraService;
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
@RequestMapping("/api/mitra")
@RequiredArgsConstructor
@Tag(name = "Mitra", description = "Manajemen data mitra dan pengirim")
@SecurityRequirement(name = "bearerAuth")
public class MitraController {

    private final MitraService mitraService;

    /**
     * Daftar mitra dengan filter opsional dan paginasi.
     * Accessible oleh ADMIN dan USER.
     */
    @GetMapping
    @Operation(summary = "Daftar Mitra", description = "Ambil daftar mitra dengan filter dan paginasi")
    public ResponseEntity<ApiResponse<PageResponse<MitraResponse>>> getAll(
            @Parameter(description = "Cari nama/kota/kode") @RequestParam(required = false) String search,
            @Parameter(description = "pengirim | penerima | agen") @RequestParam(required = false) String tipe,
            @Parameter(description = "aktif | tidak-aktif | terverifikasi") @RequestParam(required = false) String status,
            @Parameter(description = "Nama provinsi") @RequestParam(required = false) String provinsi,
            @Parameter(description = "Halaman (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Jumlah per halaman") @RequestParam(defaultValue = "9") int size) {

        return ResponseEntity.ok(ApiResponse.ok(
                mitraService.getAll(search, tipe, status, provinsi, page, size)));
    }

    /**
     * Detail satu mitra berdasarkan kode MIT-xxx.
     */
    @GetMapping("/{kodeMitra}")
    @Operation(summary = "Detail Mitra")
    public ResponseEntity<ApiResponse<MitraResponse>> getByKode(
            @PathVariable String kodeMitra) {
        return ResponseEntity.ok(ApiResponse.ok(mitraService.getByKode(kodeMitra)));
    }

    /**
     * Buat mitra baru. Hanya ADMIN.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Buat Mitra Baru")
    public ResponseEntity<ApiResponse<MitraResponse>> create(@RequestBody MitraRequest request) {
        MitraResponse created = mitraService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Mitra berhasil dibuat", created));
    }

    /**
     * Update data mitra. Hanya ADMIN.
     */
    @PutMapping("/{kodeMitra}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update Mitra")
    public ResponseEntity<ApiResponse<MitraResponse>> update(
            @PathVariable String kodeMitra,
            @RequestBody MitraRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Mitra berhasil diupdate",
                mitraService.update(kodeMitra, request)));
    }

    /**
     * Hapus mitra. Hanya ADMIN.
     */
    @DeleteMapping("/{kodeMitra}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Hapus Mitra")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String kodeMitra) {
        mitraService.delete(kodeMitra);
        return ResponseEntity.ok(ApiResponse.ok("Mitra '" + kodeMitra + "' berhasil dihapus", null));
    }
}
