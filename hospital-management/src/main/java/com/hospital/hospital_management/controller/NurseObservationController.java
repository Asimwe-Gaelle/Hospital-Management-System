package com.hospital.hospital_management.controller;

import com.hospital.hospital_management.dto.NurseObservationRequest;
import com.hospital.hospital_management.dto.NurseObservationResponse;
import com.hospital.hospital_management.service.NurseObservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nurse-observations")
@RequiredArgsConstructor
public class NurseObservationController {

    private final NurseObservationService nurseObservationService;

    @PostMapping
    public ResponseEntity<NurseObservationResponse> createObservation(
            @Valid @RequestBody NurseObservationRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(nurseObservationService.createObservation(request));
    }

    @GetMapping
    public ResponseEntity<List<NurseObservationResponse>> getAllObservations() {

        return ResponseEntity.ok(
                nurseObservationService.getAllObservations()
        );
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<NurseObservationResponse>> getPatientObservations(
            @PathVariable Long patientId) {

        return ResponseEntity.ok(
                nurseObservationService.getPatientObservations(patientId)
        );
    }

    @PutMapping("/{observationId}")
    public ResponseEntity<NurseObservationResponse> updateObservation(
            @PathVariable Long observationId,
            @Valid @RequestBody NurseObservationRequest request) {

        return ResponseEntity.ok(
                nurseObservationService.updateObservation(
                        observationId, request
                )
        );
    }

    @DeleteMapping("/{observationId}")
    public ResponseEntity<Void> deleteObservation(
            @PathVariable Long observationId) {

        nurseObservationService.deleteObservation(observationId);

        return ResponseEntity.noContent().build();
    }
}