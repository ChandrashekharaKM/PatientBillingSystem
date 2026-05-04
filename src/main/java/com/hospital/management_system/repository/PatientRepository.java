package com.hospital.management_system.repository;

import com.hospital.management_system.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    List<Patient> findByStatus(String status);
    List<Patient> findByPatientType(String patientType);
    List<Patient> findByWardNo(String wardNo);
    List<Patient> findByPatientNameContainingIgnoreCase(String name);
}