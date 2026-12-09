package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.PatientRequest;
import com.hospital.hospital_management.dto.PatientResponse;
import com.hospital.hospital_management.entity.Patient;
import com.hospital.hospital_management.entity.User;
import com.hospital.hospital_management.repository.PatientRepository;
import com.hospital.hospital_management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    @Transactional
    public PatientResponse registerPatient(PatientRequest request) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {
            throw new RuntimeException("User is not authenticated");
        }

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (patientRepository.findByUserId(user.getId()).isPresent()) {
            throw new RuntimeException(
                    "Patient profile already exists for this user");
        }

        String patientNumber = generatePatientNumber();

        Patient patient = Patient.builder()
                .patientNumber(patientNumber)
                .dateOfBirth(request.dateOfBirth())
                .gender(request.gender())
                .phoneNumber(request.phoneNumber())
                .address(request.address())
                .user(user)
                .build();

        Patient savedPatient = patientRepository.save(patient);

        return new PatientResponse(
                savedPatient.getId(),
                savedPatient.getPatientNumber(),
                user.getFullName(),
                user.getEmail(),
                savedPatient.getDateOfBirth(),
                savedPatient.getGender(),
                savedPatient.getPhoneNumber(),
                savedPatient.getAddress()
        );
    }

    private String generatePatientNumber() {

        int year = Year.now().getValue();

        long nextNumber = patientRepository.count() + 1;

        String patientNumber;

        do {
            patientNumber = String.format(
                    "PAT-%d-%04d",
                    year,
                    nextNumber
            );

            nextNumber++;

        } while (patientRepository.existsByPatientNumber(patientNumber));

        return patientNumber;
    }

    public List<PatientResponse> getAllPatients() {

        List<Patient> patients = patientRepository.findAll();

        return patients.stream()
                .map(patient -> new PatientResponse(
                        patient.getId(),
                        patient.getPatientNumber(),
                        patient.getUser().getFullName(),
                        patient.getUser().getEmail(),
                        patient.getDateOfBirth(),
                        patient.getGender(),
                        patient.getPhoneNumber(),
                        patient.getAddress()
                ))
                .toList();
    }

    public PatientResponse getPatientById(Long id) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found"));

        return new PatientResponse(
                patient.getId(),
                patient.getPatientNumber(),
                patient.getUser().getFullName(),
                patient.getUser().getEmail(),
                patient.getDateOfBirth(),
                patient.getGender(),
                patient.getPhoneNumber(),
                patient.getAddress()
        );
    }
}
