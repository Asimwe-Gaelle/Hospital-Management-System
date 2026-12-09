package com.hospital.hospital_management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PrescriptionRequest(

        @NotNull(message = "Medical record ID is required")
        Long medicalRecordId,

        @NotBlank(message = "Medication name is required")
        @Size(max = 150)
        String medicationName,

        @NotBlank(message = "Dosage is required")
        @Size(max = 100)
        String dosage,

        @NotBlank(message = "Frequency is required")
        @Size(max = 150)
        String frequency,

        @NotBlank(message = "Duration is required")
        @Size(max = 100)
        String duration,

        @Size(max = 1000)
        String instructions
) {
}