package com.hospital.hospital_management.repository;

import com.hospital.hospital_management.entity.NurseObservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NurseObservationRepository extends JpaRepository<NurseObservation, Long> {

    List<NurseObservation> findAllByOrderByObservationDateTimeDesc();

    List<NurseObservation> findByPatient_IdOrderByObservationDateTimeDesc(Long patientId);

    List<NurseObservation> findByNurse_IdOrderByObservationDateTimeDesc (Long nurseId);
}