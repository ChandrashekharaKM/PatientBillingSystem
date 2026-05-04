package com.hospital.management_system.repository;

import com.hospital.management_system.model.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    List<Equipment> findByEquipmentType(String type);
    List<Equipment> findByWardId(Long wardId);
}
