package com.hospital.hospital_management.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record NurseObservationRequest(

        @NotNull(message = "Patient ID is required")
        Long patientId,

        @NotNull(message = "Observation date and time are required")
        LocalDateTime observationDateTime,

        @Size(max = 30)
        String bloodPressure,

        @DecimalMin(value = "25.0")
        @DecimalMax(value = "45.0")
        Double temperature,

        @Positive
        Integer heartRate,

        @Positive
        Integer respiratoryRate,

        @DecimalMin(value = "0")
        @DecimalMax(value = "100")
        Integer oxygenSaturation,

        @DecimalMin(value = "0.1")
        @DecimalMax(value = "500.0")
        Double weight,

        @Size(max = 1000)
        String notes
) {
}