package com.hospital.management_system.model;

import javax.persistence.*;

@Entity
@Table(name = "lab_facilities")
public class Labfacility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "lab_id")
    private Long labId;

    @Column(name = "test_name", nullable = false)
    private String testName;

    @Column(name = "test_code", unique = true)
    private String testCode;

    @Column(name = "test_description", columnDefinition = "TEXT")
    private String description;

    private double cost;

    @Column(name = "is_available")
    private boolean isAvailable = true;

    public Labfacility() {}

    // ─── Getters and Setters ────────────────────────────────────────────────────

    public Long getLabId() { return labId; }
    public void setLabId(Long labId) { this.labId = labId; }

    public String getTestName() { return testName; }
    public void setTestName(String testName) { this.testName = testName; }

    public String getTestCode() { return testCode; }
    public void setTestCode(String testCode) { this.testCode = testCode; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }

    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }

    @Override
    public String toString() {
        return String.format("ID: %-4d | Code: %-10s | Test: %-30s | Cost: Rs.%-8.2f | Available: %s",
                labId, testCode, testName, cost, isAvailable ? "Yes" : "No");
    }
}