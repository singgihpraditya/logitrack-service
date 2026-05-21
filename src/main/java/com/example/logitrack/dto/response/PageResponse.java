package com.example.logitrack.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

/**
 * Wrapper untuk respons paginated list.
 * Digunakan di semua endpoint yang mengembalikan daftar dengan paginasi.
 */
@Getter
@Builder
public class PageResponse<T> {

    private final List<T> content;
    private final int page;        // halaman saat ini (0-based)
    private final int size;        // jumlah item per halaman
    private final long totalItems; // total semua item
    private final int totalPages;  // total halaman
    private final boolean first;
    private final boolean last;
}
