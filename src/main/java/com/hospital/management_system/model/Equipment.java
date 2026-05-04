package com.hospital.management_system.model;

import javax.persistence.*;

@Entity
@Table(name = "equipment")
public class Equipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "equipment_id")
    private Long equipmentId;

    @Column(name = "equipment_name", nullable = false)
    private String equipmentName;

    @Column(name = "equipment_type")
    private String equipmentType; // VENTILATOR, INCUBATOR, XRAY, MRI, CT_SCAN, ECG, OTHER

    @Column(name = "total_count")
    private int totalCount;

    @Column(name = "available_count")
    private int availableCount;

    @Column(name = "ward_id")
    private Long wardId;

    @Column(name = "ward_no")
    private String wardNo; // join helper

    public Equipment() {}

    // ─── Getters and Setters ────────────────────────────────────────────────────

    public Long getEquipmentId() { return equipmentId; }
    public void setEquipmentId(Long equipmentId) { this.equipmentId = equipmentId; }

    public String getEquipmentName() { return equipmentName; }
    public void setEquipmentName(String equipmentName) { this.equipmentName = equipmentName; }

    public String getEquipmentType() { return equipmentType; }
    public void setEquipmentType(String equipmentType) { this.equipmentType = equipmentType; }

    public int getTotalCount() { return totalCount; }
    public void setTotalCount(int totalCount) { this.totalCount = totalCount; }

    public int getAvailableCount() { return availableCount; }
    public void setAvailableCount(int availableCount) { this.availableCount = availableCount; }

    public Long getWardId() { return wardId; }
    public void setWardId(Long wardId) { this.wardId = wardId; }

    public String getWardNo() { return wardNo; }
    public void setWardNo(String wardNo) { this.wardNo = wardNo; }

    @Override
    public String toString() {
        return String.format("ID: %-4d | Name: %-25s | Type: %-12s | Total: %-5d | Available: %-5d | Ward: %s",
                equipmentId, equipmentName, equipmentType, totalCount, availableCount, wardNo != null ? wardNo : "N/A");
    }
}