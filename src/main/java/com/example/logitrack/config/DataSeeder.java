package com.example.logitrack.config;

import com.example.logitrack.entity.CheckerLog;
import com.example.logitrack.entity.User;
import com.example.logitrack.repository.CheckerLogRepository;
import com.example.logitrack.repository.PengirimanRepository;
import com.example.logitrack.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Seed data awal yang memerlukan BCrypt encoding (User) dan data dinamis (CheckerLog).
 * Dijalankan setelah aplikasi penuh startup, setelah data.sql selesai.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final CheckerLogRepository checkerLogRepository;
    private final PengirimanRepository pengirimanRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        seedUsers();
        seedCheckerLogs();
        log.info("DataSeeder: Seed data berhasil dimuat");
    }

    private void seedUsers() {
        if (userRepository.count() > 0) return;

        userRepository.saveAll(List.of(
                User.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("admin123"))
                        .role("ROLE_ADMIN")
                        .enabled(true)
                        .build(),
                User.builder()
                        .username("operator")
                        .password(passwordEncoder.encode("operator123"))
                        .role("ROLE_USER")
                        .enabled(true)
                        .build()
        ));

        log.info("DataSeeder: User seed selesai — admin/admin123, operator/operator123");
    }

    private void seedCheckerLogs() {
        if (checkerLogRepository.count() > 0) return;

        List<CheckerLog> logs = List.of(
                // Hub Semarang Barat
                buildLog("LGT-2026-001", "smg", "menunggu",   null,                "06:12"),
                buildLog("LGT-2026-002", "smg", "menunggu",   null,                "06:35"),
                buildLog("LGT-2026-003", "smg", "diproses",   null,                "07:02"),
                buildLog("LGT-2026-004", "smg", "masalah",    "Label rusak",       "07:20"),
                buildLog("LGT-2026-005", "smg", "diteruskan", null,                "07:48"),
                buildLog("LGT-2026-006", "smg", "diteruskan", null,                "08:05"),
                // Hub Jakarta
                buildLog("LGT-2026-007", "jkt", "menunggu",   null,                "08:22"),
                buildLog("LGT-2026-008", "jkt", "diproses",   null,                "08:40"),
                buildLog("LGT-2026-009", "jkt", "masalah",    "Kemasan bocor",     "09:10"),
                buildLog("LGT-2026-010", "jkt", "diteruskan", null,                "09:28"),
                // Hub Surabaya
                buildLog("LGT-2026-011", "sby", "menunggu",   null,                "09:45"),
                buildLog("LGT-2026-012", "sby", "diproses",   null,                "10:00"),
                buildLog("LGT-2026-013", "sby", "masalah",    "Berat tidak sesuai","10:15"),
                buildLog("LGT-2026-014", "sby", "diteruskan", null,                "10:32"),
                buildLog("LGT-2026-015", "sby", "menunggu",   null,                "10:50")
        );

        checkerLogRepository.saveAll(logs);
    }

    private CheckerLog buildLog(String resi, String checkpointKode,
                                 String status, String masalahNote, String waktuTiba) {
        return CheckerLog.builder()
                .resi(resi)
                .checkpointKode(checkpointKode)
                .status(status)
                .masalahNote(masalahNote)
                .waktuScan(LocalDateTime.now())
                .waktuTiba(waktuTiba)
                .build();
    }
}
