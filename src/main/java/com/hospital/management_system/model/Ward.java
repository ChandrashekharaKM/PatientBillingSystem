package com.hospital.management_system.model;

import javax.persistence.*;

@Entity
@Table(name = "wards")
public class Ward {
    @Id
    @Column(name = "ward_no")
    private String wardNo;

    @Column(name = "ward_type")
    private String wardType;

    @Column(name = "total_beds")
    private int totalBeds;

    @Column(name = "available_beds")
    private int availableBeds;

    @Column(name = "floor_no")
    private int floorNo;

    // Getters and Setters
    public String getWardNo() { return wardNo; }
    public void setWardNo(String wardNo) { this.wardNo = wardNo; }
    public String getWardType() { return wardType; }
    public void setWardType(String wardType) { this.wardType = wardType; }
    public int getTotalBeds() { return totalBeds; }
    public void setTotalBeds(int totalBeds) { this.totalBeds = totalBeds; }
    public int getAvailableBeds() { return availableBeds; }
    public void setAvailableBeds(int availableBeds) { this.availableBeds = availableBeds; }
    public int getFloorNo() { return floorNo; }
    public void setFloorNo(int floorNo) { this.floorNo = floorNo; }
}