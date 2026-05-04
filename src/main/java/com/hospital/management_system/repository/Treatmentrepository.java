package com.hospital.management_system.repository;

import com.hospital.management_system.model.Treatment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface Treatmentrepository extends JpaRepository<Treatment, Long> {
    List<Treatment> findByPatientIdOrderByTreatmentDateDesc(Long patientId);
    List<Treatment> findByDoctorIdOrderByTreatmentDateDesc(Long doctorId);
}