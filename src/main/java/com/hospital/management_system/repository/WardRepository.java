package com.hospital.management_system.repository;

import com.hospital.management_system.model.Ward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WardRepository extends JpaRepository<Ward, Long> {
    Ward findByWardNo(String wardNo);
}
