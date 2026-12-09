package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.PrescriptionRequest;
import com.hospital.hospital_management.dto.PrescriptionResponse;
import com.hospital.hospital_management.entity.Doctor;
import com.hospital.hospital_management.entity.MedicalRecord;
import com.hospital.hospital_management.entity.Patient;
import com.hospital.hospital_management.entity.Prescription;
import com.hospital.hospital_management.entity.User;
import com.hospital.hospital_management.enums.Role;
import com.hospital.hospital_management.repository.DoctorRepository;
import com.hospital.hospital_management.repository.MedicalRecordRepository;
import com.hospital.hospital_management.repository.PatientRepository;
import com.hospital.hospital_management.repository.PrescriptionRepository;
import com.hospital.hospital_management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    @Transactional
    public PrescriptionResponse createPrescription(PrescriptionRequest request) {

        User currentUser = getCurrentUser();

        if (currentUser.getRole() != Role.DOCTOR) {
            throw new RuntimeException("Only doctors can create prescriptions");
        }

        Doctor doctor = doctorRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Doctor profile not found"));

        MedicalRecord medicalRecord = medicalRecordRepository
                .findById(request.medicalRecordId())
                .orElseThrow(() -> new RuntimeException("Medical record not found"));

        if (!medicalRecord.getDoctor().getId().equals(doctor.getId())) {
            throw new RuntimeException(
                    "You can only prescribe medication for your own consultations"
            );
        }

        Prescription prescription = Prescription.builder()
                .medicalRecord(medicalRecord)
                .medicationName(request.medicationName())
                .dosage(request.dosage())
                .frequency(request.frequency())
                .duration(request.duration())
                .instructions(request.instructions())
                .build();

        return convertToResponse(prescriptionRepository.save(prescription));
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getAllPrescriptions() {

        User currentUser = getCurrentUser();

        if (currentUser.getRole() != Role.ADMIN) {
            throw new RuntimeException(
                    "Only administrators can view all prescriptions"
            );
        }

        return prescriptionRepository.findAllByOrderByPrescribedAtDesc()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getPatientPrescriptions(Long patientId) {

        User currentUser = getCurrentUser();

        List<Prescription> prescriptions =
                prescriptionRepository
                        .findByMedicalRecord_Patient_IdOrderByPrescribedAtDesc(patientId);

        if (currentUser.getRole() == Role.PATIENT) {

            Patient patient = patientRepository.findByUserId(currentUser.getId())
                    .orElseThrow(() -> new RuntimeException("Patient profile not found"));

            if (!patient.getId().equals(patientId)) {
                throw new RuntimeException(
                        "You can only view your own prescriptions"
                );
            }

        } else if (currentUser.getRole() == Role.DOCTOR) {

            Doctor doctor = doctorRepository.findByUserId(currentUser.getId())
                    .orElseThrow(() -> new RuntimeException("Doctor profile not found"));

            prescriptions = prescriptions.stream()
                    .filter(prescription ->
                            prescription.getMedicalRecord().getDoctor().getId()
                                    .equals(doctor.getId()))
                    .toList();

        } else if (currentUser.getRole() != Role.ADMIN
                && currentUser.getRole() != Role.NURSE) {

            throw new RuntimeException(
                    "You are not authorized to view these prescriptions"
            );
        }

        return prescriptions.stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional
    public PrescriptionResponse updatePrescription(
            Long prescriptionId,
            PrescriptionRequest request) {

        User currentUser = getCurrentUser();

        if (currentUser.getRole() != Role.DOCTOR) {
            throw new RuntimeException("Only doctors can update prescriptions");
        }

        Doctor doctor = doctorRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Doctor profile not found"));

        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new RuntimeException("Prescription not found"));

        if (!prescription.getMedicalRecord().getDoctor().getId()
                .equals(doctor.getId())) {
            throw new RuntimeException(
                    "You can only update your own prescriptions"
            );
        }

        MedicalRecord medicalRecord = medicalRecordRepository
                .findById(request.medicalRecordId())
                .orElseThrow(() -> new RuntimeException("Medical record not found"));

        if (!medicalRecord.getDoctor().getId().equals(doctor.getId())) {
            throw new RuntimeException(
                    "You can only use your own medical records"
            );
        }

        prescription.setMedicalRecord(medicalRecord);
        prescription.setMedicationName(request.medicationName());
        prescription.setDosage(request.dosage());
        prescription.setFrequency(request.frequency());
        prescription.setDuration(request.duration());
        prescription.setInstructions(request.instructions());

        return convertToResponse(prescriptionRepository.save(prescription));
    }

    @Transactional
    public void deletePrescription(Long prescriptionId) {

        User currentUser = getCurrentUser();

        if (currentUser.getRole() != Role.ADMIN) {
            throw new RuntimeException(
                    "Only administrators can delete prescriptions"
            );
        }

        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new RuntimeException("Prescription not found"));

        prescriptionRepository.delete(prescription);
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

    private PrescriptionResponse convertToResponse(Prescription prescription) {

        MedicalRecord medicalRecord = prescription.getMedicalRecord();

        return new PrescriptionResponse(
                prescription.getId(),
                medicalRecord.getId(),
                medicalRecord.getPatient().getPatientNumber(),
                medicalRecord.getPatient().getUser().getFullName(),
                medicalRecord.getDoctor().getUser().getFullName(),
                prescription.getMedicationName(),
                prescription.getDosage(),
                prescription.getFrequency(),
                prescription.getDuration(),
                prescription.getInstructions(),
                prescription.getPrescribedAt()
        );
    }
}