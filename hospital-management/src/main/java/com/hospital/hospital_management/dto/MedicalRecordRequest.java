package com.hospital.hospital_management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record MedicalRecordRequest(

        @NotNull(message = "Patient ID is required")
        Long patientId,

        @NotNull(message = "Consultation date is required")
        LocalDateTime consultationDate,

        @NotBlank(message = "Symptoms are required")
        @Size(max = 1000)
        String symptoms,

        @NotBlank(message = "Diagnosis is required")
        @Size(max = 2000)
        String diagnosis,

        @Size(max = 2000)
        String treatment,

        @Size(max = 2000)
        String notes
) {
}