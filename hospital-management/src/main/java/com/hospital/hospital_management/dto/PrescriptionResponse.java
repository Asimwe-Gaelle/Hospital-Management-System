package com.hospital.hospital_management.dto;

import java.time.LocalDateTime;

public record PrescriptionResponse(
        Long id,
        Long medicalRecordId,
        String patientNumber,
        String patientName,
        String doctorName,
        String medicationName,
        String dosage,
        String frequency,
        String duration,
        String instructions,
        LocalDateTime prescribedAt
) {
}