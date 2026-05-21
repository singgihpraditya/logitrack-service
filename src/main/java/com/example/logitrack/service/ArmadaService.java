package com.example.logitrack.service;

import com.example.logitrack.dto.request.ArmadaStatusRequest;
import com.example.logitrack.dto.response.ArmadaResponse;
import com.example.logitrack.entity.Armada;
import com.example.logitrack.exception.ResourceNotFoundException;
import com.example.logitrack.repository.ArmadaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ArmadaService {

    private final ArmadaRepository armadaRepository;

    public List<ArmadaResponse> getAll() {
        return armadaRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<ArmadaResponse> getByStatus(String status) {
        return armadaRepository.findByStatus(status)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public ArmadaResponse getByKode(String kodeArmada) {
        return toResponse(findOrThrow(kodeArmada));
    }

    @Transactional
    public ArmadaResponse updateStatus(String kodeArmada, ArmadaStatusRequest request) {
        Armada armada = findOrThrow(kodeArmada);

        if (request.getStatus()    != null) armada.setStatus(request.getStatus());
        if (request.getLatitude()  != null) armada.setLatitude(request.getLatitude());
        if (request.getLongitude() != null) armada.setLongitude(request.getLongitude());
        if (request.getKecepatan() != null) armada.setKecepatan(request.getKecepatan());
        if (request.getMuatan()    != null) armada.setMuatan(request.getMuatan());
        if (request.getTujuan()    != null) armada.setTujuan(request.getTujuan());

        Armada saved = armadaRepository.save(armada);
        log.info("Armada '{}' diupdate ke status '{}'", kodeArmada, saved.getStatus());
        return toResponse(saved);
    }

    // ─── Helpers ────────────────────────────────────────────
    private Armada findOrThrow(String kodeArmada) {
        return armadaRepository.findByKodeArmada(kodeArmada)
                .orElseThrow(() -> new ResourceNotFoundException("Armada", kodeArmada));
    }

    private ArmadaResponse toResponse(Armada a) {
        return ArmadaResponse.builder()
                .id(a.getId())
                .kodeArmada(a.getKodeArmada())
                .driver(a.getDriver())
                .muatan(a.getMuatan())
                .kapasitas(a.getKapasitas())
                .status(a.getStatus())
                .latitude(a.getLatitude())
                .longitude(a.getLongitude())
                .kecepatan(a.getKecepatan())
                .tujuan(a.getTujuan())
                .build();
    }
}
