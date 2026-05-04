package com.hospital.management_system.model;

import javax.persistence.*;
import java.sql.Timestamp;

@Entity
@Table(name = "hospital_users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "full_name")
    private String fullName;

    private String role; // ADMIN, DOCTOR, CLERK, LAB_PERSONNEL

    private String email;
    private String phone;

    private String specialisation;

    @Column(name = "med_reg_no")
    private String medRegNo;

    private String department;

    @Column(name = "employee_id")
    private String employeeId;

    @Column(name = "lab_section")
    private String labSection;

    @Column(name = "is_active")
    private boolean isActive = true;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Timestamp createdAt;

    public User() {}

    public User(Long userId, String username, String fullName, String role,
                String email, String phone, boolean isActive) {
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
        this.email = email;
        this.phone = phone;
        this.isActive = isActive;
    }

    // ─── Getters and Setters ────────────────────────────────────────────────────

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getSpecialisation() { return specialisation; }
    public void setSpecialisation(String specialisation) { this.specialisation = specialisation; }

    public String getMedRegNo() { return medRegNo; }
    public void setMedRegNo(String medRegNo) { this.medRegNo = medRegNo; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public String getLabSection() { return labSection; }
    public void setLabSection(String labSection) { this.labSection = labSection; }

    @Override
    public String toString() {
        return String.format("ID: %-5d | Name: %-25s | Role: %-15s | Username: %-15s | Active: %s",
                userId, fullName, role, username, isActive ? "Yes" : "No");
    }
}