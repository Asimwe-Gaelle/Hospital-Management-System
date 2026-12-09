package com.hospital.hospital_management.dto;

import java.time.LocalDateTime;

public record MedicalRecordResponse(
        Long id,
        String patientNumber,
        String patientName,
        String doctorName,
        LocalDateTime consultationDate,
        String symptoms,
        String diagnosis,
        String treatment,
        String notes,
        LocalDateTime createdAt
) {
}