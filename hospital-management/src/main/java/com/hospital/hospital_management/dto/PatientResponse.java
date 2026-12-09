package com.hospital.hospital_management.dto;

import com.hospital.hospital_management.enums.Gender;

import java.time.LocalDate;

public record PatientResponse(
        Long id,
        String patientNumber,
        String fullName,
        String email,
        LocalDate dateOfBirth,
        Gender gender,
        String phoneNumber,
        String address
) {
}
