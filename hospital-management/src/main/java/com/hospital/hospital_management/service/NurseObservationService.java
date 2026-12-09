package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.NurseObservationRequest;
import com.hospital.hospital_management.dto.NurseObservationResponse;
import com.hospital.hospital_management.entity.NurseObservation;
import com.hospital.hospital_management.entity.Patient;
import com.hospital.hospital_management.entity.User;
import com.hospital.hospital_management.enums.Role;
import com.hospital.hospital_management.repository.NurseObservationRepository;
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
public class NurseObservationService {

    private final NurseObservationRepository nurseObservationRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    @Transactional
    public NurseObservationResponse createObservation(
            NurseObservationRequest request) {

        User currentUser = getCurrentUser();

        if (currentUser.getRole() != Role.NURSE) {
            throw new RuntimeException("Only nurses can record observations");
        }

        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        NurseObservation observation = NurseObservation.builder()
                .patient(patient)
                .nurse(currentUser)
                .observationDateTime(request.observationDateTime())
                .bloodPressure(request.bloodPressure())
                .temperature(request.temperature())
                .heartRate(request.heartRate())
                .respiratoryRate(request.respiratoryRate())
                .oxygenSaturation(request.oxygenSaturation())
                .weight(request.weight())
                .notes(request.notes())
                .build();

        return convertToResponse(
                nurseObservationRepository.save(observation)
        );
    }

    @Transactional(readOnly = true)
    public List<NurseObservationResponse> getAllObservations() {

        User currentUser = getCurrentUser();

        if (currentUser.getRole() != Role.ADMIN) {
            throw new RuntimeException(
                    "Only administrators can view all observations"
            );
        }

        return nurseObservationRepository
                .findAllByOrderByObservationDateTimeDesc()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<NurseObservationResponse> getPatientObservations(
            Long patientId) {

        User currentUser = getCurrentUser();

        List<NurseObservation> observations =
                nurseObservationRepository
                        .findByPatient_IdOrderByObservationDateTimeDesc(patientId);

        if (currentUser.getRole() == Role.PATIENT) {

            Patient patient = patientRepository.findByUserId(currentUser.getId())
                    .orElseThrow(() -> new RuntimeException(
                            "Patient profile not found"
                    ));

            if (!patient.getId().equals(patientId)) {
                throw new RuntimeException(
                        "You can only view your own observations"
                );
            }

        } else if (currentUser.getRole() != Role.ADMIN
                && currentUser.getRole() != Role.DOCTOR
                && currentUser.getRole() != Role.NURSE) {

            throw new RuntimeException(
                    "You are not authorized to view these observations"
            );
        }

        return observations.stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional
    public NurseObservationResponse updateObservation(
            Long observationId,
            NurseObservationRequest request) {

        User currentUser = getCurrentUser();

        if (currentUser.getRole() != Role.NURSE) {
            throw new RuntimeException("Only nurses can update observations");
        }

        NurseObservation observation =
                nurseObservationRepository.findById(observationId)
                        .orElseThrow(() -> new RuntimeException(
                                "Observation not found"
                        ));

        if (!observation.getNurse().getId().equals(currentUser.getId())) {
            throw new RuntimeException(
                    "You can only update observations you recorded"
            );
        }

        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        observation.setPatient(patient);
        observation.setObservationDateTime(request.observationDateTime());
        observation.setBloodPressure(request.bloodPressure());
        observation.setTemperature(request.temperature());
        observation.setHeartRate(request.heartRate());
        observation.setRespiratoryRate(request.respiratoryRate());
        observation.setOxygenSaturation(request.oxygenSaturation());
        observation.setWeight(request.weight());
        observation.setNotes(request.notes());

        return convertToResponse(
                nurseObservationRepository.save(observation)
        );
    }

    @Transactional
    public void deleteObservation(Long observationId) {

        User currentUser = getCurrentUser();

        if (currentUser.getRole() != Role.ADMIN) {
            throw new RuntimeException(
                    "Only administrators can delete observations"
            );
        }

        NurseObservation observation =
                nurseObservationRepository.findById(observationId)
                        .orElseThrow(() -> new RuntimeException(
                                "Observation not found"
                        ));

        nurseObservationRepository.delete(observation);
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

    private NurseObservationResponse convertToResponse(
            NurseObservation observation) {

        return new NurseObservationResponse(
                observation.getId(),
                observation.getPatient().getPatientNumber(),
                observation.getPatient().getUser().getFullName(),
                observation.getNurse().getFullName(),
                observation.getObservationDateTime(),
                observation.getBloodPressure(),
                observation.getTemperature(),
                observation.getHeartRate(),
                observation.getRespiratoryRate(),
                observation.getOxygenSaturation(),
                observation.getWeight(),
                observation.getNotes(),
                observation.getCreatedAt()
        );
    }
}