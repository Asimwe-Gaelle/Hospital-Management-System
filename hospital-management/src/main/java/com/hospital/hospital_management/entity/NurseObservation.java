package com.hospital.hospital_management.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "nurse_observations")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NurseObservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nurse_user_id", nullable = false)
    private User nurse;

    @Column(nullable = false)
    private LocalDateTime observationDateTime;

    @Column(length = 30)
    private String bloodPressure;

    private Double temperature;

    private Integer heartRate;

    private Integer respiratoryRate;

    private Integer oxygenSaturation;

    private Double weight;

    @Column(length = 1000)
    private String notes;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }
}