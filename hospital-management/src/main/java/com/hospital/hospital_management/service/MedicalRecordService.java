package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.MedicalRecordRequest;
import com.hospital.hospital_management.dto.MedicalRecordResponse;
import com.hospital.hospital_management.entity.Doctor;
import com.hospital.hospital_management.entity.MedicalRecord;
import com.hospital.hospital_management.entity.Patient;
import com.hospital.hospital_management.entity.User;
import com.hospital.hospital_management.enums.Role;
import com.hospital.hospital_management.repository.DoctorRepository;
import com.hospital.hospital_management.repository.MedicalRecordRepository;
import com.hospital.hospital_management.repository.PatientRepository;
import com.hospital.hospital_management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    @Transactional
    public MedicalRecordResponse createMedicalRecord(MedicalRecordRequest request) {

        User currentUser = getCurrentUser();

        if (currentUser.getRole() != Role.DOCTOR) {
            throw new RuntimeException("Only doctors can create medical records");
        }

        Doctor doctor = doctorRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Doctor profile not found"));

        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        MedicalRecord medicalRecord = MedicalRecord.builder()
                .patient(patient)
                .doctor(doctor)
                .consultationDate(request.consultationDate())
                .symptoms(request.symptoms())
                .diagnosis(request.diagnosis())
                .treatment(request.treatment())
                .notes(request.notes())
                .build();

        return convertToResponse(medicalRecordRepository.save(medicalRecord));
    }

    @Transactional(readOnly = true)
    public List<MedicalRecordResponse> getAllMedicalRecords() {

        User currentUser = getCurrentUser();

        if (currentUser.getRole() != Role.ADMIN) {
            throw new RuntimeException("Only administrators can view all medical records");
        }

        return medicalRecordRepository.findAllByOrderByConsultationDateDesc()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MedicalRecordResponse> getPatientMedicalRecords(Long patientId) {

        User currentUser = getCurrentUser();

        List<MedicalRecord> records =
                medicalRecordRepository.findByPatient_IdOrderByConsultationDateDesc(patientId);

        if (currentUser.getRole() == Role.PATIENT) {

            Patient patient = patientRepository.findByUserId(currentUser.getId())
                    .orElseThrow(() -> new RuntimeException("Patient profile not found"));

            if (!patient.getId().equals(patientId)) {
                throw new RuntimeException("You can only view your own medical records");
            }

        } else if (currentUser.getRole() == Role.DOCTOR) {

            Doctor doctor = doctorRepository.findByUserId(currentUser.getId())
                    .orElseThrow(() -> new RuntimeException("Doctor profile not found"));

            records = records.stream()
                    .filter(record -> record.getDoctor().getId().equals(doctor.getId()))
                    .toList();

        } else if (currentUser.getRole() != Role.ADMIN
                && currentUser.getRole() != Role.NURSE) {

            throw new RuntimeException("You are not authorized to view these medical records");
        }

        return records.stream()
                .map(this::convertToResponse)
                .toList();
    }

    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new RuntimeException("User is not authenticated");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private MedicalRecordResponse convertToResponse(MedicalRecord record) {

        return new MedicalRecordResponse(
                record.getId(),
                record.getPatient().getPatientNumber(),
                record.getPatient().getUser().getFullName(),
                record.getDoctor().getUser().getFullName(),
                record.getConsultationDate(),
                record.getSymptoms(),
                record.getDiagnosis(),
                record.getTreatment(),
                record.getNotes(),
                record.getCreatedAt()
        );
    }
}