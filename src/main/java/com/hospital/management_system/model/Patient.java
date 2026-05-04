package com.hospital.management_system.model;

import javax.persistence.*;
import java.sql.Date;
import java.sql.Timestamp;

@Entity
@Table(name = "patients")
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "patient_id")
    private Long patientId;

    @Column(name = "patient_name", nullable = false)
    private String patientName;

    private int age;
    private String gender;

    @Column(name = "blood_group")
    private String bloodGroup;

    private String address;
    private String phone;

    @Column(name = "emergency_contact")
    private String emergencyContact;

    @Column(name = "patient_type")
    private String patientType; // INPATIENT, OUTPATIENT

    @Column(name = "ward_no")
    private String wardNo;

    @Column(name = "bed_no")
    private String bedNo;

    @Column(name = "date_of_admission")
    private Date dateOfAdmission;

    @Column(name = "past_history", columnDefinition = "TEXT")
    private String pastHistory;

    @Column(name = "current_ailment")
    private String currentAilment;

    private String status; // ADMITTED, DISCHARGED, UNDER_TREATMENT

    @Column(name = "bill_amount")
    private double billAmount;

    private String treatment;
    private String medicines;

    @Column(name = "days_stayed")
    private int daysStayed;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Timestamp createdAt;

    public Patient() {}

    // ─── Getters and Setters ────────────────────────────────────────────────────

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }

    public String getPatientType() { return patientType; }
    public void setPatientType(String patientType) { this.patientType = patientType; }

    public String getWardNo() { return wardNo; }
    public void setWardNo(String wardNo) { this.wardNo = wardNo; }

    public String getBedNo() { return bedNo; }
    public void setBedNo(String bedNo) { this.bedNo = bedNo; }

    public Date getDateOfAdmission() { return dateOfAdmission; }
    public void setDateOfAdmission(Date dateOfAdmission) { this.dateOfAdmission = dateOfAdmission; }

    public String getPastHistory() { return pastHistory; }
    public void setPastHistory(String pastHistory) { this.pastHistory = pastHistory; }

    public String getCurrentAilment() { return currentAilment; }
    public void setCurrentAilment(String ailment) { this.currentAilment = ailment; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getBillAmount() { return billAmount; }
    public void setBillAmount(double billAmount) { this.billAmount = billAmount; }

    public String getTreatment() { return treatment; }
    public void setTreatment(String treatment) { this.treatment = treatment; }

    public String getMedicines() { return medicines; }
    public void setMedicines(String medicines) { this.medicines = medicines; }

    public int getDaysStayed() { return daysStayed; }
    public void setDaysStayed(int daysStayed) { this.daysStayed = daysStayed; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return String.format(
            "ID: %-5d | Name: %-20s | Age: %-3d | Type: %-10s | Ward: %-8s | Status: %s",
            patientId, patientName, age, patientType, wardNo, status
        );
    }
}