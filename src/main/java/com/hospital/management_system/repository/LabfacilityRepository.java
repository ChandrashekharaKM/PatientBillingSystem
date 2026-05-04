package com.hospital.management_system.repository;

import com.hospital.management_system.model.Labfacility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LabfacilityRepository extends JpaRepository<Labfacility, Long> {
    Labfacility findByTestCode(String testCode);
}
