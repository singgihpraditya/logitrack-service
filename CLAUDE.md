# LogiTrack Service — Backend RESTful API

Template backend Java yang mudah dibaca dan di-maintain, dirancang agar junior programmer bisa langsung kontribusi dengan mengikuti pola yang sudah ada.

## Tech Stack

| Teknologi | Versi | Kegunaan |
|-----------|-------|----------|
| Java | 17 | Bahasa utama |
| Spring Boot | 3.2.3 | Framework utama |
| Spring Security | 6.x | JWT Stateless auth |
| Spring Data JPA | 3.x | ORM + repository |
| H2 Database | runtime | In-memory DB (dev/test) |
| Lombok | latest | Boilerplate reduction |
| JJWT | 0.12.3 | JWT generate & validate |
| SpringDoc OpenAPI | 2.3.0 | Swagger UI otomatis |
| AspectJ | - | AOP logging |
| Log4j2 | - | Rolling file logger |
| Thymeleaf | - | Landing page HTML |

---

## Struktur Package

```
com.example.logitrack/
├── aspect/         → AOP: log otomatis entry/exit/durasi di controller & service
├── config/         → SecurityConfig, OpenApiConfig, DataSeeder
├── controller/     → REST endpoint, hanya routing + validasi sederhana
├── dto/
│   ├── request/    → POJO input dari client (Lombok @Getter @NoArgsConstructor)
│   └── response/   → POJO output ke client (Lombok @Getter @Builder)
├── entity/         → JPA entity (tabel DB)
├── exception/      → Custom exception + GlobalExceptionHandler
├── repository/     → Spring Data JPA interface + JPQL query
├── security/       → JwtUtil, JwtFilter, UserDetailsServiceImpl
└── service/        → Business logic, satu-satunya tempat boleh menulis logika
```

---

## Cara Menjalankan

```bash
# Dari root project
mvn spring-boot:run

# Atau build dulu
mvn clean package
java -jar target/logitrack-service-1.0.0.jar
```

URL penting setelah running:

| URL | Deskripsi |
|-----|-----------|
| `http://localhost:8080` | Landing page (Thymeleaf) |
| `http://localhost:8080/swagger-ui.html` | Swagger UI — test semua endpoint |
| `http://localhost:8080/h2-console` | H2 database console |
| `http://localhost:8080/api-docs` | OpenAPI JSON spec |

**H2 Console login:**
- JDBC URL: `jdbc:h2:mem:logitrackdb`
- Username: `sa`
- Password: *(kosong)*

---

## Konfigurasi Utama (application.yml)

```yaml
server.port: 8080
spring.jpa.hibernate.ddl-auto: create-drop   # Tabel dibuat ulang setiap restart
spring.jpa.defer-datasource-initialization: true    # data.sql jalan SETELAH Hibernate buat tabel
# ⚠️  Harus di bawah spring.jpa, BUKAN spring.sql.init — jika salah tempat → "Table not found"

jwt.secret: <Base64 encoded>
jwt.expiration: 600000   # 10 menit (ms)
```

**Urutan startup data:**
1. DDL: Hibernate buat tabel dari entity
2. `data.sql`: seed mitra, pengiriman, armada, checkpoint
3. `DataSeeder.java` (ApplicationRunner): seed user (BCrypt) + checker_log

---

## Kredensial Default

| Username | Password | Role |
|----------|----------|------|
| `admin` | `admin123` | `ROLE_ADMIN` |
| `operator` | `operator123` | `ROLE_USER` |

Password di-encode BCrypt oleh `DataSeeder.java`, **bukan** disimpan plaintext.

---

## Format Respons — Aturan Wajib

**Semua endpoint HARUS mengembalikan `ApiResponse<T>`**, tidak boleh return plain object.

```java
// ✅ Benar
return ResponseEntity.ok(ApiResponse.ok(data));
return ResponseEntity.ok(ApiResponse.ok("Pesan sukses", data));
return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Dibuat", data));

// ❌ Salah — jangan return langsung
return ResponseEntity.ok(data);
```

**Struktur JSON response:**
```json
{
  "success": true,
  "message": "OK",
  "data": { ... },
  "timestamp": "2026-05-21T10:30:00"
}
```

**Untuk error** (ditangani GlobalExceptionHandler, tidak perlu tulis manual):
```json
{
  "success": false,
  "message": "Error",
  "error": "Mitra dengan identifier 'MIT-999' tidak ditemukan",
  "timestamp": "2026-05-21T10:30:00"
}
```

---

## Format Respons List — PageResponse

Semua endpoint yang mengembalikan daftar dengan paginasi **harus menggunakan `PageResponse<T>`**, bukan `Page<T>` dari Spring langsung.

```java
// Di service, konversi Page<Entity> ke PageResponse<DTO>:
return PageResponse.<MitraResponse>builder()
        .content(page.getContent().stream().map(this::toResponse).collect(Collectors.toList()))
        .page(page.getNumber())
        .size(page.getSize())
        .totalItems(page.getTotalElements())
        .totalPages(page.getTotalPages())
        .first(page.isFirst())
        .last(page.isLast())
        .build();
```

**Query parameter standar untuk semua list endpoint:**
- `page` (default: 0) — halaman ke-n, 0-based
- `size` (default: 10) — jumlah item per halaman

---

## Exception Handling — Aturan Wajib

**Jangan pernah return error response manual di controller atau service.**
Lempar exception, biarkan `GlobalExceptionHandler` yang handle.

```java
// ✅ Benar — lempar exception
throw new ResourceNotFoundException("Mitra", kodeMitra);
throw new BusinessException("Kode mitra sudah digunakan");

// ❌ Salah — jangan return error response dari service/controller
return ResponseEntity.badRequest().body(ApiResponse.error("..."));
```

**Exception yang tersedia:**

| Exception | HTTP Status | Kapan dipakai |
|-----------|-------------|---------------|
| `ResourceNotFoundException(resource, id)` | 404 | Data tidak ditemukan |
| `BusinessException(message)` | 400 | Pelanggaran aturan bisnis |
| `IllegalArgumentException` | 400 | Argumen tidak valid |
| `AccessDeniedException` | 403 | Tidak punya izin (auto dari Spring Security) |
| `AuthenticationException` | 401 | Token invalid/expired (auto) |
| `Exception` (catch-all) | 500 | Error tidak terduga |

---

## Security — JWT & Role

**Flow autentikasi:**
```
POST /api/auth/login → AuthController → AuthService → AuthenticationManager
→ JwtUtil.generateToken() → return token
```

**Flow per request:**
```
Request → JwtFilter.doFilterInternal()
  → extract "Authorization: Bearer <token>"
  → JwtUtil.isTokenValid()
  → set SecurityContextHolder
  → lanjut ke controller
```

**Role yang ada:**
- `ROLE_ADMIN` — full akses: baca + tulis + hapus semua resource
- `ROLE_USER` — baca saja (GET), plus semua operasi checker

**Aturan akses di SecurityConfig:**
```java
// GET boleh semua role
.requestMatchers(HttpMethod.GET, "/api/mitra/**").hasAnyRole("ADMIN", "USER")

// POST/PUT/DELETE hanya ADMIN
.requestMatchers("/api/mitra/**").hasRole("ADMIN")

// Checker: semua role boleh GET + POST + PUT
.requestMatchers(HttpMethod.POST, "/api/checker/**").hasAnyRole("ADMIN", "USER")
```

**URL publik** (tidak perlu token):
- `/api/auth/**`, `/swagger-ui/**`, `/api-docs/**`, `/h2-console/**`, `/`, `/index`

**JWT Claims:**
```json
{
  "sub": "admin",
  "roles": ["ROLE_ADMIN"],
  "iat": 1716285600,
  "exp": 1716286200
}
```

---

## Logging — AOP Otomatis

`LoggingAspect.java` secara otomatis log semua method di controller (INFO) dan service (DEBUG). **Tidak perlu tambah log di setiap method secara manual.**

Log yang dihasilkan:
```
→ [MitraController] getAll
← [MitraController] getAll selesai dalam 42ms

→ Service: MitraService.getAll
← Service: MitraService.getAll (38ms)

✗ [MitraController] getByKode gagal dalam 5ms — ResourceNotFoundException: Mitra dengan identifier 'MIT-999' tidak ditemukan
```

**Kapan boleh tambah log manual:**
- Log bisnis penting di service: `log.info("Mitra baru dibuat: {}", kodeMitra)`
- Debug detail: `log.debug("Filter params: wilayah={}, layanan={}", wilayah, layanan)`

**Format log (log4j2.xml):**
```
2026-05-21 10:30:00.123 | INFO  | http-nio-8080-exec-1 | c.e.l.controller.MitraController | → [MitraController] getAll
```

**File log:** `logs/app.log` — rolling harian + 10MB, history 30 hari.

---

## Menambah Fitur Baru

Ikuti urutan layer ini secara konsisten:

### 1. Entity
```java
@Entity
@Table(name = "nama_tabel")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class NamaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // ... fields
}
```

### 2. Repository
```java
public interface NamaRepository extends JpaRepository<NamaEntity, Long> {
    Optional<NamaEntity> findByKode(String kode);

    @Query("SELECT e FROM NamaEntity e WHERE (:param IS NULL OR e.field = :param)")
    Page<NamaEntity> findWithFilters(@Param("param") String param, Pageable pageable);
}
```

> Untuk filter opsional di JPQL: gunakan pola `(:param IS NULL OR e.field = :param)`.
> Kirimkan `null` (bukan string kosong) agar kondisi ini benar.

### 3. DTO Request
```java
@Getter
@NoArgsConstructor
public class NamaRequest {
    private String field1;
    private Integer field2;
}
```

### 4. DTO Response
```java
@Getter
@Builder
public class NamaResponse {
    private Long id;
    private String field1;
}
```

### 5. Service
```java
@Slf4j
@Service
@RequiredArgsConstructor
public class NamaService {

    private final NamaRepository namaRepository;

    public PageResponse<NamaResponse> getAll(int page, int size) { ... }
    public NamaResponse getById(Long id) { ... }

    @Transactional
    public NamaResponse create(NamaRequest request) { ... }

    @Transactional
    public NamaResponse update(Long id, NamaRequest request) { ... }

    @Transactional
    public void delete(Long id) { ... }

    // Mapper selalu private, di bawah sendiri
    private NamaResponse toResponse(NamaEntity e) { ... }
}
```

### 6. Controller
```java
@RestController
@RequestMapping("/api/nama")
@RequiredArgsConstructor
@Tag(name = "Nama", description = "Deskripsi singkat")
@SecurityRequirement(name = "bearerAuth")
public class NamaController {

    private final NamaService namaService;

    @GetMapping
    @Operation(summary = "Daftar Nama")
    public ResponseEntity<ApiResponse<PageResponse<NamaResponse>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok(namaService.getAll(page, size)));
    }
}
```

### 7. Seed Data (opsional)
Tambahkan di `data.sql` untuk data statis, atau di `DataSeeder.java` untuk data yang butuh logic/BCrypt.

---

## Lombok — Konvensi Wajib

| Kelas | Annotation yang dipakai |
|-------|------------------------|
| Entity | `@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor` |
| DTO Request | `@Getter @NoArgsConstructor` |
| DTO Response | `@Getter @Builder` |
| Service | `@Slf4j @Service @RequiredArgsConstructor` |
| Controller | `@RestController @RequiredArgsConstructor` |
| Exception Handler | `@Slf4j @RestControllerAdvice` |

**Catatan `@Builder.Default`:** Field dengan nilai default di dalam `@Builder` class harus pakai `@Builder.Default`, contoh:
```java
@Builder.Default
private boolean enabled = true;

@Builder.Default
private final LocalDateTime timestamp = LocalDateTime.now();
```

---

## Entitas & Nilai yang Valid

### User
- `role`: `ROLE_ADMIN` | `ROLE_USER`

### Mitra
- `tipe`: `pengirim` | `penerima` | `agen`
- `status`: `aktif` | `tidak-aktif` | `terverifikasi`
- `kodeMitra`: format `MIT-001` s/d `MIT-999`

### Pengiriman
- `wilayah`: `sumatera` | `jawa` | `kalimantan` | `sulawesi` | `bali` | `papua`
- `layanan`: `reguler` | `express` | `kargo`
- `status`: `delivered` | `transit` | `delayed` | `pending`
- `resi`: format `LGT-YYYY-NNNNN`

### Armada
- `status`: `aktif` | `idle` | `perawatan`
- `kodeArmada`: format `XXX-NNN` (contoh: `JKT-078`)

### CheckerLog (Checker Checkpoint)
- `status`: `menunggu` → `diproses` → `diteruskan` (atau `masalah` dari `diproses`)
- `checkpointKode`: `smg` | `jkt` | `sby` | `bdg` | `mdn`

**State machine checker:**
```
menunggu ──scan──► diproses ──forward──► diteruskan
                       │
                     flag issue
                       │
                       ▼
                    masalah ──resolve──► diteruskan
```

---

## REST API — Daftar Lengkap

| Method | Path | Role | Deskripsi |
|--------|------|------|-----------|
| POST | `/api/auth/login` | Public | Login → JWT token |
| POST | `/api/auth/register` | ADMIN | Daftarkan user baru |
| GET | `/api/dashboard/summary` | ALL | KPI + 10 pengiriman terbaru |
| GET | `/api/mitra` | ALL | Daftar mitra (filter: search, tipe, status, provinsi) |
| GET | `/api/mitra/{kodeMitra}` | ALL | Detail satu mitra |
| POST | `/api/mitra` | ADMIN | Buat mitra baru |
| PUT | `/api/mitra/{kodeMitra}` | ADMIN | Update mitra |
| DELETE | `/api/mitra/{kodeMitra}` | ADMIN | Hapus mitra |
| GET | `/api/pengiriman` | ALL | Daftar (filter: wilayah, layanan, status, dari, sampai) |
| GET | `/api/pengiriman/{resi}` | ALL | Detail by nomor resi |
| POST | `/api/pengiriman` | ADMIN | Buat pengiriman baru |
| PUT | `/api/pengiriman/{resi}` | ADMIN | Update pengiriman |
| DELETE | `/api/pengiriman/{resi}` | ADMIN | Hapus pengiriman |
| GET | `/api/armada` | ALL | List armada (filter: `?status=aktif`) |
| GET | `/api/armada/{kode}` | ALL | Detail armada |
| PUT | `/api/armada/{kode}/status` | ALL | Update posisi/status |
| GET | `/api/checker/queue` | ALL | Antrian paket di checkpoint |
| GET | `/api/checker/stats` | ALL | Statistik per checkpoint |
| POST | `/api/checker/scan` | ALL | Scan paket |
| PUT | `/api/checker/forward/{resi}` | ALL | Teruskan paket |
| PUT | `/api/checker/flag/{resi}` | ALL | Tandai bermasalah |
| PUT | `/api/checker/resolve/{resi}` | ALL | Selesaikan masalah |

---

## Cara Test di Swagger UI

1. Buka `http://localhost:8080/swagger-ui.html`
2. Expand `Auth` → `POST /api/auth/login`
3. Klik **Try it out** → isi body:
   ```json
   { "username": "admin", "password": "admin123" }
   ```
4. Copy nilai `token` dari response
5. Klik tombol **Authorize** (kunci 🔒) di pojok kanan atas
6. Paste token → **Authorize** → semua endpoint sekarang terautentikasi

---

## Aturan Penting — Jangan Dilanggar

1. **Jangan return object langsung dari controller** — selalu bungkus dengan `ApiResponse<T>`
2. **Jangan tulis logika bisnis di controller** — pindahkan ke service
3. **Jangan throw exception generik** — pakai `ResourceNotFoundException` atau `BusinessException`
4. **Jangan hardcode password plaintext** — selalu encode dengan `PasswordEncoder`
5. **Jangan skip `@Transactional`** di method service yang menulis ke DB
6. **Jangan ubah `ddl-auto: create-drop`** ke `update` tanpa diskusi — ini in-memory DB untuk dev
7. **Jangan commit secret/key** ke version control — gunakan environment variable untuk production
