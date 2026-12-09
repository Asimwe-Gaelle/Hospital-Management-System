package com.hospital.hospital_management.dto;

import java.time.LocalDateTime;

public record NurseObservationResponse(
        Long id,
        String patientNumber,
        String patientName,
        String nurseName,
        LocalDateTime observationDateTime,
        String bloodPressure,
        Double temperature,
        Integer heartRate,
        Integer respiratoryRate,
        Integer oxygenSaturation,
        Double weight,
        String notes,
        LocalDateTime createdAt
) {
}