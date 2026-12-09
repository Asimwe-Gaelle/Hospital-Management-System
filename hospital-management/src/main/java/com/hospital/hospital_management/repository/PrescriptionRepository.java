package com.hospital.hospital_management.repository;

import com.hospital.hospital_management.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    List<Prescription> findAllByOrderByPrescribedAtDesc();

    List<Prescription> findByMedicalRecord_Patient_IdOrderByPrescribedAtDesc(
            Long patientId
    );

    List<Prescription> findByMedicalRecord_Doctor_IdOrderByPrescribedAtDesc(
            Long doctorId
    );
}