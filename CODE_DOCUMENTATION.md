# Hospital Management System (HMS) - Code Documentation

This document provides a comprehensive overview of the refactored Hospital Management System. The application has been modernized from a console-based JDBC application into a full-fledged **Spring Boot Web Application** utilizing **Spring Data JPA**, **H2 In-Memory Database**, and **Thymeleaf HTML templates**.

## 1. System Architecture

- **Backend Framework**: Spring Boot 2.7.18
- **Language**: Java 1.8
- **Database**: H2 In-Memory Database (No external SQL server required)
- **ORM**: Spring Data JPA / Hibernate (using `javax.persistence`)
- **Frontend**: HTML5, Thymeleaf Template Engine, Bootstrap 5 (CSS framework)
- **Build Tool**: Maven

## 2. Directory Structure

```text
management-system/
├── pom.xml                                   # Maven dependencies and build configuration
└── src/
    └── main/
        ├── java/com/hospital/management_system/
        │   ├── ManagementSystemApplication.java  # Spring Boot Main Entry Point
        │   ├── controller/
        │   │   └── HospitalController.java       # Central Web Controller for all views
        │   ├── model/                            # JPA Entities (Database Tables)
        │   │   ├── Patient.java
        │   │   ├── User.java
        │   │   ├── Ward.java
        │   │   ├── Equipment.java
        │   │   ├── Labfacility.java
        │   │   ├── Treatment.java
        │   │   └── Invoice.java
        │   └── repository/                       # Spring Data JPA Interfaces
        │       ├── PatientRepository.java
        │       ├── UserRepository.java
        │       ├── WardRepository.java
        │       ├── EquipmentRepository.java
        │       ├── LabfacilityRepository.java
        │       ├── Treatmentrepository.java
        │       └── Invoicerepository.java
        └── resources/
            ├── application.properties            # DB Configuration (H2) and Server Settings
            └── templates/                        # Thymeleaf HTML Views
                ├── index.html                    # Main Dashboard & Patient Registration
                ├── doctor.html                   # Doctor's Assessment View
                ├── reports.html                  # Admin Metrics and Revenue Reports
                ├── users.html                    # Staff & User Management UI
                ├── wards.html                    # Ward & Bed Management UI
                ├── equipment.html                # Equipment Tracking UI
                ├── lab.html                      # Lab Facilities Management UI
                └── invoices.html                 # Billing & Invoicing UI
```

---

## 3. Data Models (Entities)

All models are located in the `model` package and are annotated with `@Entity`. They automatically map to database tables via Hibernate.

1. **Patient (`patients` table)**
   - Core model storing patient details: name, age, ailment, ward allocation, admission dates, billing totals, and current status (`ADMITTED`, `TREATED`, `DISCHARGED`).
2. **User (`users` table)**
   - Manages system authentication and authorization. Stores usernames, hashed passwords, roles (`ADMIN`, `DOCTOR`, `CLERK`, `LAB_PERSONNEL`), and active status.
3. **Ward (`wards` table)**
   - Tracks hospital wings/wards. Includes total bed counts, available beds, floor number, and ward type (e.g., `ICU`, `GENERAL`).
4. **Equipment (`equipment` table)**
   - Tracks hospital assets like Ventilators and MRI scanners. Stores total vs. available counts and their assigned ward location.
5. **Labfacility (`lab_facilities` table)**
   - Stores available diagnostic tests, their associated costs, test codes, and current availability status.
6. **Treatment (`treatments` table)**
   - Historical records of patient treatments. Links a patient to a doctor, storing diagnosis, prescribed medicines, IV fluids, and discharge notes.
7. **Invoice (`invoices` table)**
   - Financial ledger recording generated bills. Breaks down bed, medicine, lab, and doctor charges. Tracks payment status (`PAID`, `PENDING`) and payment mode.

---

## 4. Repositories (Data Access Layer)

All repositories are located in the `repository` package. By extending `JpaRepository<T, ID>`, Spring Data automatically provides standard CRUD operations (save, findById, findAll, delete).

Custom query methods defined:
- `PatientRepository`: `findByStatus()`, `findByPatientType()`, `findByWardId()`
- `UserRepository`: `findByUsername()`, `findByRoleAndIsActiveTrue()`
- `WardRepository`: `findByWardNo()`
- `Treatmentrepository`: `findByPatientIdOrderByTreatmentDateDesc()`
- `Invoicerepository`: `findByPatientIdOrderByInvoiceDateDesc()`

---

## 5. Controller (Routing & Logic)

**`HospitalController.java`**
This controller serves as the bridge between the frontend Thymeleaf views and the backend JPA repositories.

- `@GetMapping("/")` -> Returns `index.html`. Fetches all patients and displays them.
- `@PostMapping("/register")` -> Receives form data from `index.html`, saves a new `Patient` to the database, and redirects to the dashboard.
- `@GetMapping("/doctor/{id}")` -> Fetches a specific patient by ID and returns `doctor.html` for assessment.
- `@PostMapping("/doctor/update")` -> Processes doctor input (treatment, medicines, days stayed), calculates the `billAmount`, updates patient status to `TREATED`, and saves.
- `@GetMapping("/reports")` -> Calculates total revenue, total patient count, and treated patient count, then passes metrics to `reports.html`.
- `@GetMapping("/users", "/wards", "/equipment", "/lab", "/invoices")` -> Static UI routing for the newly generated feature dashboards.

---

## 6. Frontend UI (Templates)

All UI files use **Bootstrap 5** for a responsive, modern, and clean design.
- **Dynamic Data Injection**: Thymeleaf syntax (e.g., `th:text`, `th:each`) is used to dynamically loop through Java Collections and display database records.
- **Consistent Navigation**: Every page includes a top navigation bar enabling seamless transitions between Dashboard, Staff, Wards, Equipment, Lab Tests, Billing, and Reports.
- **Forms & Actions**: Includes fully styled forms (like Patient Registration and Doctor Assessment) that map to the controller's `@PostMapping` endpoints.

---

## 7. Configuration Details

**`application.properties`**
```properties
# H2 Database Connection
spring.datasource.url=jdbc:h2:mem:hospitaldb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# H2 Web Console Configuration (Accessible at http://localhost:8080/h2-console)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# Hibernate Auto DDL Generation (Automatically creates tables based on @Entity classes)
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
```

## 8. How to Build & Run

1. Open your terminal in the project root directory.
2. Run the application:
   ```bash
   mvnw.cmd spring-boot:run
   ```
3. Open your web browser and navigate to: **`http://localhost:8080`**
4. To view the raw database, go to **`http://localhost:8080/h2-console`** (JDBC URL: `jdbc:h2:mem:hospitaldb`, User: `sa`, Password: `[blank]`).


## 9. Source Code

### src\main\java\com\hospital\management_system\controller\HospitalController.java
``java
package com.hospital.management_system.controller;

import com.hospital.management_system.model.Patient;
import com.hospital.management_system.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class HospitalController {

    @Autowired
    private PatientRepository patientRepo;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("patients", patientRepo.findAll());
        return "index";
    }

    // CLERK: Register Patient
    @PostMapping("/register")
    public String register(@ModelAttribute Patient patient) {
        if(patient.getStatus() == null) {
            patient.setStatus("ADMITTED");
        }
        patientRepo.save(patient);
        return "redirect:/";
    }

    // DOCTOR: View page to add treatment
    @GetMapping("/doctor/{id}")
    public String doctorView(@PathVariable Long id, Model model) {
        model.addAttribute("patient", patientRepo.findById(id).orElse(null));
        return "doctor";
    }

    @PostMapping("/doctor/update")
    public String updateTreatment(@RequestParam Long id, 
                                  @RequestParam String treatment, 
                                  @RequestParam String medicines, 
                                  @RequestParam int days) {
        Patient p = patientRepo.findById(id).orElse(null);
        if (p != null) {
            p.setTreatment(treatment);
            p.setMedicines(medicines);
            p.setDaysStayed(days);
            // Logic: $200 per day + $50 fee
            p.setBillAmount((days * 200) + 50);
            p.setStatus("TREATED");
            patientRepo.save(p);
        }
        return "redirect:/";
    }

    // ADMIN: Reports
    @GetMapping("/reports")
    public String reports(Model model) {
        java.util.List<Patient> patients = patientRepo.findAll();
        model.addAttribute("total", patients.size());
        
        long treated = patients.stream().filter(p -> "TREATED".equals(p.getStatus())).count();
        model.addAttribute("treatedCount", treated);
        
        double revenue = patients.stream().mapToDouble(Patient::getBillAmount).sum();
        model.addAttribute("revenue", revenue);
        
        model.addAttribute("patients", patients);
        return "reports";
    }

    // ADMIN: Users Management
    @GetMapping("/users")
    public String users() {
        return "users";
    }

    // ADMIN: Ward Management
    @GetMapping("/wards")
    public String wards() {
        return "wards";
    }

    // STAFF: Equipment Tracking
    @GetMapping("/equipment")
    public String equipment() {
        return "equipment";
    }

    // LAB: Lab Facilities
    @GetMapping("/lab")
    public String lab() {
        return "lab";
    }

    // CLERK: Billing & Invoices
    @GetMapping("/invoices")
    public String invoices() {
        return "invoices";
    }
}
``

### src\main\java\com\hospital\management_system\model\Equipment.java
``java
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
``

### src\main\java\com\hospital\management_system\model\Invoice.java
``java
package com.hospital.management_system.model;

import javax.persistence.*;
import java.sql.Date;
import java.sql.Timestamp;

@Entity
@Table(name = "invoices")
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "invoice_id")
    private Long invoiceId;

    @Column(name = "patient_id")
    private Long patientId;

    @Column(name = "patient_name")
    private String patientName; // denormalized helper

    @Column(name = "generated_by")
    private Long generatedBy;

    @Column(name = "generated_by_name")
    private String generatedByName;

    @Column(name = "invoice_date")
    private Date invoiceDate;

    @Column(name = "bed_charges")
    private double bedCharges;

    @Column(name = "medicine_charges")
    private double medicineCharges;

    @Column(name = "lab_charges")
    private double labCharges;

    @Column(name = "doctor_charges")
    private double doctorCharges;

    @Column(name = "other_charges")
    private double otherCharges;

    @Column(name = "total_amount")
    private double totalAmount;

    private double discount;

    @Column(name = "net_amount")
    private double netAmount;

    @Column(name = "payment_status")
    private String paymentStatus; // PENDING, PAID, PARTIAL

    @Column(name = "payment_mode")
    private String paymentMode;   // CASH, CARD, UPI, INSURANCE, NONE

    private String notes;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Timestamp createdAt;

    public Invoice() {}

    // ─── Getters and Setters ────────────────────────────────────────────────────

    public Long getInvoiceId() { return invoiceId; }
    public void setInvoiceId(Long invoiceId) { this.invoiceId = invoiceId; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public Long getGeneratedBy() { return generatedBy; }
    public void setGeneratedBy(Long generatedBy) { this.generatedBy = generatedBy; }

    public String getGeneratedByName() { return generatedByName; }
    public void setGeneratedByName(String generatedByName) { this.generatedByName = generatedByName; }

    public Date getInvoiceDate() { return invoiceDate; }
    public void setInvoiceDate(Date invoiceDate) { this.invoiceDate = invoiceDate; }

    public double getBedCharges() { return bedCharges; }
    public void setBedCharges(double bedCharges) { this.bedCharges = bedCharges; }

    public double getMedicineCharges() { return medicineCharges; }
    public void setMedicineCharges(double medicineCharges) { this.medicineCharges = medicineCharges; }

    public double getLabCharges() { return labCharges; }
    public void setLabCharges(double labCharges) { this.labCharges = labCharges; }

    public double getDoctorCharges() { return doctorCharges; }
    public void setDoctorCharges(double doctorCharges) { this.doctorCharges = doctorCharges; }

    public double getOtherCharges() { return otherCharges; }
    public void setOtherCharges(double otherCharges) { this.otherCharges = otherCharges; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }

    public double getNetAmount() { return netAmount; }
    public void setNetAmount(double netAmount) { this.netAmount = netAmount; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
``

### src\main\java\com\hospital\management_system\model\Labfacility.java
``java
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

    @Column(columnDefinition = "TEXT")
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
``

### src\main\java\com\hospital\management_system\model\Patient.java
``java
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
``

### src\main\java\com\hospital\management_system\model\Treatment.java
``java
package com.hospital.management_system.model;

import javax.persistence.*;
import java.sql.Date;
import java.sql.Timestamp;

@Entity
@Table(name = "treatments")
public class Treatment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "treatment_id")
    private Long treatmentId;

    @Column(name = "patient_id")
    private Long patientId;

    @Column(name = "doctor_id")
    private Long doctorId;

    @Column(name = "patient_name")
    private String patientName; // join helper

    @Column(name = "doctor_name")
    private String doctorName;  // join helper

    private String diagnosis;

    @Column(name = "treatment_given")
    private String treatmentGiven;

    private String medicines;

    @Column(name = "iv_fluids")
    private String ivFluids;

    @Column(name = "days_advised")
    private int daysAdvised;

    @Column(name = "treatment_date")
    private Date treatmentDate;

    @Column(name = "discharge_date")
    private Date dischargeDate;

    @Column(name = "discharge_notes", columnDefinition = "TEXT")
    private String dischargeNotes;

    @Column(name = "follow_up_date")
    private Date followUpDate;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Timestamp createdAt;

    public Treatment() {}

    // ─── Getters and Setters ────────────────────────────────────────────────────

    public Long getTreatmentId() { return treatmentId; }
    public void setTreatmentId(Long treatmentId) { this.treatmentId = treatmentId; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getTreatmentGiven() { return treatmentGiven; }
    public void setTreatmentGiven(String treatmentGiven) { this.treatmentGiven = treatmentGiven; }

    public String getMedicines() { return medicines; }
    public void setMedicines(String medicines) { this.medicines = medicines; }

    public String getIvFluids() { return ivFluids; }
    public void setIvFluids(String ivFluids) { this.ivFluids = ivFluids; }

    public int getDaysAdvised() { return daysAdvised; }
    public void setDaysAdvised(int daysAdvised) { this.daysAdvised = daysAdvised; }

    public Date getTreatmentDate() { return treatmentDate; }
    public void setTreatmentDate(Date treatmentDate) { this.treatmentDate = treatmentDate; }

    public Date getDischargeDate() { return dischargeDate; }
    public void setDischargeDate(Date dischargeDate) { this.dischargeDate = dischargeDate; }

    public String getDischargeNotes() { return dischargeNotes; }
    public void setDischargeNotes(String dischargeNotes) { this.dischargeNotes = dischargeNotes; }

    public Date getFollowUpDate() { return followUpDate; }
    public void setFollowUpDate(Date followUpDate) { this.followUpDate = followUpDate; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
``

### src\main\java\com\hospital\management_system\model\User.java
``java
package com.hospital.management_system.model;

import javax.persistence.*;
import java.sql.Timestamp;

@Entity
@Table(name = "users")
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

    @Override
    public String toString() {
        return String.format("ID: %-5d | Name: %-25s | Role: %-15s | Username: %-15s | Active: %s",
                userId, fullName, role, username, isActive ? "Yes" : "No");
    }
}
``

### src\main\java\com\hospital\management_system\model\Ward.java
``java
package com.hospital.management_system.model;

import javax.persistence.*;

@Entity
@Table(name = "wards")
public class Ward {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ward_id")
    private Long wardId;

    @Column(name = "ward_no", unique = true, nullable = false)
    private String wardNo;

    @Column(name = "ward_type")
    private String wardType; // ICU, MATERNITY, OUTPATIENT, INPATIENT, GENERAL

    @Column(name = "total_beds")
    private int totalBeds;

    @Column(name = "available_beds")
    private int availableBeds;

    @Column(name = "floor_no")
    private int floorNo;

    public Ward() {}

    // ─── Getters and Setters ────────────────────────────────────────────────────

    public Long getWardId() { return wardId; }
    public void setWardId(Long wardId) { this.wardId = wardId; }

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

    @Override
    public String toString() {
        return String.format("ID: %-4d | Ward No: %-8s | Type: %-12s | Total Beds: %-5d | Available: %-5d | Floor: %d",
                wardId, wardNo, wardType, totalBeds, availableBeds, floorNo);
    }
}
``

### src\main\java\com\hospital\management_system\repository\EquipmentRepository.java
``java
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

``

### src\main\java\com\hospital\management_system\repository\Invoicerepository.java
``java
package com.hospital.management_system.repository;

import com.hospital.management_system.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface Invoicerepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByPatientIdOrderByInvoiceDateDesc(Long patientId);
    List<Invoice> findByPaymentStatusOrderByInvoiceDateDesc(String paymentStatus);
}
``

### src\main\java\com\hospital\management_system\repository\LabfacilityRepository.java
``java
package com.hospital.management_system.repository;

import com.hospital.management_system.model.Labfacility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LabfacilityRepository extends JpaRepository<Labfacility, Long> {
    Labfacility findByTestCode(String testCode);
}

``

### src\main\java\com\hospital\management_system\repository\PatientRepository.java
``java
package com.hospital.management_system.repository;

import com.hospital.management_system.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    List<Patient> findByStatus(String status);
    List<Patient> findByPatientType(String patientType);
    List<Patient> findByWardId(Long wardId);
    List<Patient> findByPatientNameContainingIgnoreCase(String name);
}
``

### src\main\java\com\hospital\management_system\repository\Treatmentrepository.java
``java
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
``

### src\main\java\com\hospital\management_system\repository\WardRepository.java
``java
package com.hospital.management_system.repository;

import com.hospital.management_system.model.Ward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WardRepository extends JpaRepository<Ward, Long> {
    Ward findByWardNo(String wardNo);
}

``

### src\main\java\com\hospital\management_system\ManagementSystemApplication.java
``java
package com.hospital.management_system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ManagementSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(ManagementSystemApplication.class, args);
	}

}

``

### src\main\resources\templates\doctor.html
``html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title>Doctor View - HMS</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <style>
        body { background-color: #f8f9fa; }
        .card { border: none; border-radius: 1rem; box-shadow: 0 4px 15px rgba(0,0,0,0.05); }
        .patient-card { background: linear-gradient(135deg, #198754, #20c997); color: white; border-radius: 1rem; padding: 2rem; margin-bottom: 2rem; }
        .btn-custom { border-radius: 20px; padding: 0.5rem 1.5rem; font-weight: 500; }
    </style>
</head>
<body class="container mt-4 mb-5">
    
    <nav class="navbar navbar-expand-lg navbar-light bg-white rounded-pill shadow-sm mb-4 px-4">
        <a class="navbar-brand fw-bold text-primary" href="/">🔙 Back to Dashboard</a>
    </nav>

    <div th:if="${patient == null}" class="alert alert-danger rounded-3">
        Patient not found!
    </div>

    <div th:if="${patient != null}">
        <div class="patient-card shadow-sm">
            <h2 class="fw-bold mb-3">🩺 Doctor's Assessment</h2>
            <div class="row fs-5">
                <div class="col-md-4">
                    <strong>Patient Name:</strong> <span th:text="${patient.patientName}"></span>
                </div>
                <div class="col-md-4">
                    <strong>Age:</strong> <span th:text="${patient.age}"></span>
                </div>
                <div class="col-md-4">
                    <strong>Symptoms:</strong> <span th:text="${patient.currentAilment}"></span>
                </div>
            </div>
        </div>

        <div class="row justify-content-center">
            <div class="col-md-8">
                <div class="card">
                    <div class="card-header bg-white border-0 pt-4 px-4">
                        <h4 class="fw-bold text-success mb-0">Provide Treatment & Prescription</h4>
                    </div>
                    <div class="card-body p-4">
                        <form action="/doctor/update" method="post">
                            <input type="hidden" name="id" th:value="${patient.patientId}">
                            
                            <div class="mb-3">
                                <label class="form-label fw-semibold text-muted">Diagnosis & Treatment Plan</label>
                                <textarea name="treatment" rows="3" class="form-control bg-light" required th:text="${patient.treatment}"></textarea>
                            </div>
                            
                            <div class="mb-3">
                                <label class="form-label fw-semibold text-muted">Prescribed Medicines</label>
                                <input type="text" name="medicines" class="form-control form-control-lg bg-light" required th:value="${patient.medicines}">
                            </div>
                            
                            <div class="mb-4">
                                <label class="form-label fw-semibold text-muted">Days Admitted / Advised Rest</label>
                                <input type="number" name="days" class="form-control form-control-lg bg-light" required th:value="${patient.daysStayed == 0 ? '' : patient.daysStayed}">
                            </div>
                            
                            <button type="submit" class="btn btn-success btn-lg w-100 btn-custom shadow-sm">Save Treatment Record</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </div>
</body>
</html>

``

### src\main\resources\templates\equipment.html
``html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title>Equipment Tracking - HMS</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <style>
        body { background-color: #f8f9fa; }
        .table-custom { background: white; border-radius: 1rem; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.05); }
    </style>
</head>
<body class="container mt-4 mb-5">
    
    <nav class="navbar navbar-expand-lg navbar-light bg-white rounded-pill shadow-sm mb-4 px-4">
        <a class="navbar-brand fw-bold text-primary" href="/">🔙 Back to Dashboard</a>
    </nav>

    <div class="d-flex justify-content-between align-items-center mb-4">
        <h2 class="fw-bold text-dark mb-0">🩺 Equipment Tracking</h2>
        <button class="btn btn-primary rounded-pill px-4">+ Register Equipment</button>
    </div>

    <div class="table-responsive table-custom">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
                <tr>
                    <th class="ps-4">ID</th>
                    <th>Equipment Name</th>
                    <th>Type</th>
                    <th>Assigned Ward</th>
                    <th>Total Count</th>
                    <th class="text-end pe-4">Available</th>
                </tr>
            </thead>
            <tbody>
                <!-- Placeholder for equipment, dynamic rendering goes here -->
                <tr>
                    <td class="ps-4 fw-bold text-muted">#101</td>
                    <td class="fw-semibold">Portable Ventilator V-Pro</td>
                    <td>VENTILATOR</td>
                    <td>W-101</td>
                    <td>5</td>
                    <td class="text-end pe-4 fw-bold text-success">2</td>
                </tr>
                <tr>
                    <td class="ps-4 fw-bold text-muted">#102</td>
                    <td class="fw-semibold">MRI Scanner Model X</td>
                    <td>MRI</td>
                    <td>Radiology</td>
                    <td>1</td>
                    <td class="text-end pe-4 fw-bold text-success">1</td>
                </tr>
            </tbody>
        </table>
    </div>

</body>
</html>

``

### src\main\resources\templates\index.html
``html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title>HMS Dashboard</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <style>
        body { background-color: #f8f9fa; }
        .hero { background: linear-gradient(135deg, #0d6efd, #0dcaf0); color: white; padding: 3rem 2rem; border-radius: 1rem; margin-bottom: 2rem; box-shadow: 0 4px 15px rgba(0,0,0,0.1); }
        .card { border: none; border-radius: 1rem; box-shadow: 0 4px 6px rgba(0,0,0,0.05); transition: transform 0.2s; }
        .card:hover { transform: translateY(-5px); }
        .table-custom { background: white; border-radius: 1rem; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.05); }
        .btn-custom { border-radius: 20px; padding: 0.5rem 1.5rem; font-weight: 500; }
    </style>
</head>
<body class="container mt-4 mb-5">
    
    <nav class="navbar navbar-expand-lg navbar-light bg-white rounded-pill shadow-sm mb-4 px-4">
        <a class="navbar-brand fw-bold text-primary" href="/">🏥 Medilink HMS</a>
        <div class="collapse navbar-collapse">
            <ul class="navbar-nav ms-auto">
                <li class="nav-item"><a class="nav-link fw-bold" href="/">Dashboard</a></li>
                <li class="nav-item"><a class="nav-link fw-bold text-secondary" href="/users">Staff</a></li>
                <li class="nav-item"><a class="nav-link fw-bold text-secondary" href="/wards">Wards</a></li>
                <li class="nav-item"><a class="nav-link fw-bold text-secondary" href="/equipment">Equipment</a></li>
                <li class="nav-item"><a class="nav-link fw-bold text-secondary" href="/lab">Lab Tests</a></li>
                <li class="nav-item"><a class="nav-link fw-bold text-secondary" href="/invoices">Billing</a></li>
                <li class="nav-item"><a class="nav-link fw-bold text-success ms-2" href="/reports">Admin Reports</a></li>
            </ul>
        </div>
    </nav>

    <div class="hero text-center">
        <h1 class="display-4 fw-bold mb-3">Hospital Management System</h1>
        <p class="fs-4 mb-0 opacity-75">Automated tracking for Admin, Doctors, and Clerks.</p>
    </div>

    <div class="row g-4 mb-5">
        <div class="col-md-5">
            <div class="card h-100">
                <div class="card-header bg-white border-0 pt-4 pb-0 px-4">
                    <h4 class="fw-bold text-primary mb-0">📋 Register New Patient</h4>
                </div>
                <div class="card-body p-4">
                    <form action="/register" method="post">
                        <div class="mb-3">
                            <label class="form-label fw-semibold text-muted">Patient Name</label>
                            <input type="text" name="patientName" placeholder="Enter full name" class="form-control form-control-lg bg-light" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label fw-semibold text-muted">Ailment / Symptoms</label>
                            <input type="text" name="currentAilment" placeholder="Describe symptoms" class="form-control form-control-lg bg-light">
                        </div>
                        <div class="mb-4">
                            <label class="form-label fw-semibold text-muted">Age</label>
                            <input type="number" name="age" placeholder="Patient age" class="form-control form-control-lg bg-light" required>
                        </div>
                        <button type="submit" class="btn btn-primary btn-lg w-100 btn-custom shadow-sm">Register Patient</button>
                    </form>
                </div>
            </div>
        </div>

        <div class="col-md-7">
            <div class="card h-100">
                <div class="card-header bg-white border-0 pt-4 pb-0 px-4 d-flex justify-content-between align-items-center">
                    <h4 class="fw-bold text-primary mb-0">🛏️ Admitted Patients</h4>
                    <span class="badge bg-primary rounded-pill px-3 py-2" th:text="${patients.size()} + ' Total'">0 Total</span>
                </div>
                <div class="card-body p-4">
                    <div class="table-responsive table-custom">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="table-light">
                                <tr>
                                    <th class="ps-3">ID</th>
                                    <th>Name</th>
                                    <th>Ailment</th>
                                    <th>Status</th>
                                    <th class="text-end pe-3">Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                <tr th:each="p : ${patients}">
                                    <td class="ps-3 fw-bold text-muted" th:text="'#' + ${p.patientId}">#1</td>
                                    <td class="fw-semibold text-dark" th:text="${p.patientName}">John Doe</td>
                                    <td th:text="${p.currentAilment}">Fever</td>
                                    <td>
                                        <span class="badge rounded-pill" 
                                              th:classappend="${p.treatment == null ? 'bg-warning text-dark' : 'bg-success'}"
                                              th:text="${p.treatment == null ? 'Pending' : 'Treated'}">Pending</span>
                                    </td>
                                    <td class="text-end pe-3">
                                        <a th:href="@{/doctor/{id}(id=${p.patientId})}" class="btn btn-sm btn-outline-primary rounded-pill px-3">
                                            Doctor View
                                        </a>
                                    </td>
                                </tr>
                                <tr th:if="${#lists.isEmpty(patients)}">
                                    <td colspan="5" class="text-center py-4 text-muted">No patients registered yet.</td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    </div>
</body>
</html>
``

### src\main\resources\templates\invoices.html
``html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title>Invoices & Billing - HMS</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <style>
        body { background-color: #f8f9fa; }
        .table-custom { background: white; border-radius: 1rem; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.05); }
    </style>
</head>
<body class="container mt-4 mb-5">
    
    <nav class="navbar navbar-expand-lg navbar-light bg-white rounded-pill shadow-sm mb-4 px-4">
        <a class="navbar-brand fw-bold text-primary" href="/">🔙 Back to Dashboard</a>
    </nav>

    <div class="d-flex justify-content-between align-items-center mb-4">
        <h2 class="fw-bold text-dark mb-0">💳 Invoices & Billing</h2>
        <button class="btn btn-primary rounded-pill px-4">+ Generate Invoice</button>
    </div>

    <div class="table-responsive table-custom">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
                <tr>
                    <th class="ps-4">Inv. ID</th>
                    <th>Patient Name</th>
                    <th>Date</th>
                    <th>Net Amount (Rs)</th>
                    <th>Mode</th>
                    <th class="text-end pe-4">Status</th>
                </tr>
            </thead>
            <tbody>
                <!-- Placeholder for invoices, dynamic rendering goes here -->
                <tr>
                    <td class="ps-4 fw-bold text-muted">#INV-1001</td>
                    <td class="fw-semibold">John Doe</td>
                    <td>2026-05-01</td>
                    <td class="fw-bold text-dark">5000.00</td>
                    <td>CARD</td>
                    <td class="text-end pe-4"><span class="badge bg-success">PAID</span></td>
                </tr>
                <tr>
                    <td class="ps-4 fw-bold text-muted">#INV-1002</td>
                    <td class="fw-semibold">Jane Smith</td>
                    <td>2026-05-02</td>
                    <td class="fw-bold text-dark">1500.00</td>
                    <td>-</td>
                    <td class="text-end pe-4"><span class="badge bg-warning text-dark">PENDING</span></td>
                </tr>
            </tbody>
        </table>
    </div>

</body>
</html>

``

### src\main\resources\templates\lab.html
``html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title>Lab Facilities - HMS</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <style>
        body { background-color: #f8f9fa; }
        .table-custom { background: white; border-radius: 1rem; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.05); }
    </style>
</head>
<body class="container mt-4 mb-5">
    
    <nav class="navbar navbar-expand-lg navbar-light bg-white rounded-pill shadow-sm mb-4 px-4">
        <a class="navbar-brand fw-bold text-primary" href="/">🔙 Back to Dashboard</a>
    </nav>

    <div class="d-flex justify-content-between align-items-center mb-4">
        <h2 class="fw-bold text-dark mb-0">🔬 Lab Facilities & Tests</h2>
        <button class="btn btn-primary rounded-pill px-4">+ Add Lab Test</button>
    </div>

    <div class="table-responsive table-custom">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
                <tr>
                    <th class="ps-4">Code</th>
                    <th>Test Name</th>
                    <th>Description</th>
                    <th>Cost (Rs)</th>
                    <th class="text-end pe-4">Availability</th>
                </tr>
            </thead>
            <tbody>
                <!-- Placeholder for lab facilities, dynamic rendering goes here -->
                <tr>
                    <td class="ps-4 fw-bold text-muted">CBC001</td>
                    <td class="fw-semibold">Complete Blood Count</td>
                    <td>Standard blood test profile</td>
                    <td>500.00</td>
                    <td class="text-end pe-4"><span class="badge bg-success">Available</span></td>
                </tr>
                <tr>
                    <td class="ps-4 fw-bold text-muted">LFP002</td>
                    <td class="fw-semibold">Liver Function Test</td>
                    <td>Tests for liver enzymes</td>
                    <td>1200.00</td>
                    <td class="text-end pe-4"><span class="badge bg-danger">Out of Service</span></td>
                </tr>
            </tbody>
        </table>
    </div>

</body>
</html>

``

### src\main\resources\templates\reports.html
``html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title>Admin Reports - HMS</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <style>
        body { background-color: #f8f9fa; }
        .stat-card { border: none; border-radius: 1rem; padding: 2rem; color: white; box-shadow: 0 4px 15px rgba(0,0,0,0.1); }
        .bg-gradient-1 { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
        .bg-gradient-2 { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); color: #1a5c38;}
        .bg-gradient-3 { background: linear-gradient(135deg, #f6d365 0%, #fda085 100%); color: #8a4835;}
        .table-custom { background: white; border-radius: 1rem; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.05); }
    </style>
</head>
<body class="container mt-4 mb-5">
    
    <nav class="navbar navbar-expand-lg navbar-light bg-white rounded-pill shadow-sm mb-4 px-4">
        <a class="navbar-brand fw-bold text-primary" href="/">🔙 Back to Dashboard</a>
    </nav>

    <div class="d-flex justify-content-between align-items-center mb-4">
        <h2 class="fw-bold text-dark mb-0">📊 Management Reports</h2>
        <button class="btn btn-outline-secondary rounded-pill px-4" onclick="window.print()">🖨️ Print Report</button>
    </div>

    <div class="row g-4 mb-5">
        <div class="col-md-4">
            <div class="stat-card bg-gradient-1 text-center h-100">
                <h5 class="opacity-75 mb-2">Total Patients</h5>
                <h1 class="display-3 fw-bold mb-0" th:text="${total}">0</h1>
            </div>
        </div>
        <div class="col-md-4">
            <div class="stat-card bg-gradient-2 text-center h-100">
                <h5 class="opacity-75 mb-2">Patients Treated</h5>
                <h1 class="display-3 fw-bold mb-0" th:text="${treatedCount}">0</h1>
            </div>
        </div>
        <div class="col-md-4">
            <div class="stat-card bg-gradient-3 text-center h-100">
                <h5 class="opacity-75 mb-2">Total Revenue</h5>
                <h1 class="display-3 fw-bold mb-0">$<span th:text="${revenue}">0</span></h1>
            </div>
        </div>
    </div>

    <h4 class="fw-bold text-secondary mb-3">Recent Patient Billing</h4>
    <div class="table-responsive table-custom">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
                <tr>
                    <th class="ps-4">ID</th>
                    <th>Patient Name</th>
                    <th>Status</th>
                    <th>Days Stayed</th>
                    <th class="text-end pe-4">Bill Amount</th>
                </tr>
            </thead>
            <tbody>
                <tr th:each="p : ${patients}">
                    <td class="ps-4 fw-bold text-muted" th:text="'#' + ${p.patientId}">#1</td>
                    <td class="fw-semibold" th:text="${p.patientName}">John Doe</td>
                    <td>
                        <span class="badge rounded-pill" 
                              th:classappend="${p.status == 'TREATED' ? 'bg-success' : 'bg-warning text-dark'}"
                              th:text="${p.status}">Status</span>
                    </td>
                    <td th:text="${p.daysStayed}">0</td>
                    <td class="text-end pe-4 fw-bold text-success" th:text="'$' + ${p.billAmount}">$0.00</td>
                </tr>
                <tr th:if="${#lists.isEmpty(patients)}">
                    <td colspan="5" class="text-center py-4 text-muted">No patient records available.</td>
                </tr>
            </tbody>
        </table>
    </div>

</body>
</html>

``

### src\main\resources\templates\users.html
``html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title>Staff Management - HMS</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <style>
        body { background-color: #f8f9fa; }
        .table-custom { background: white; border-radius: 1rem; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.05); }
    </style>
</head>
<body class="container mt-4 mb-5">
    
    <nav class="navbar navbar-expand-lg navbar-light bg-white rounded-pill shadow-sm mb-4 px-4">
        <a class="navbar-brand fw-bold text-primary" href="/">🔙 Back to Dashboard</a>
    </nav>

    <div class="d-flex justify-content-between align-items-center mb-4">
        <h2 class="fw-bold text-dark mb-0">👥 Staff & User Management</h2>
        <button class="btn btn-primary rounded-pill px-4">+ Add New User</button>
    </div>

    <div class="table-responsive table-custom">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
                <tr>
                    <th class="ps-4">ID</th>
                    <th>Full Name</th>
                    <th>Role</th>
                    <th>Username</th>
                    <th>Contact</th>
                    <th class="text-end pe-4">Status</th>
                </tr>
            </thead>
            <tbody>
                <!-- Placeholder for users, dynamic rendering goes here -->
                <tr>
                    <td class="ps-4 fw-bold text-muted">#1</td>
                    <td class="fw-semibold">Dr. Alice Smith</td>
                    <td><span class="badge bg-info text-dark">DOCTOR</span></td>
                    <td>asmith</td>
                    <td>alice@hospital.com</td>
                    <td class="text-end pe-4"><span class="badge bg-success">Active</span></td>
                </tr>
                <tr>
                    <td class="ps-4 fw-bold text-muted">#2</td>
                    <td class="fw-semibold">Bob Jones</td>
                    <td><span class="badge bg-secondary">CLERK</span></td>
                    <td>bjones</td>
                    <td>bob@hospital.com</td>
                    <td class="text-end pe-4"><span class="badge bg-success">Active</span></td>
                </tr>
            </tbody>
        </table>
    </div>

</body>
</html>

``

### src\main\resources\templates\wards.html
``html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title>Ward Management - HMS</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <style>
        body { background-color: #f8f9fa; }
        .table-custom { background: white; border-radius: 1rem; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.05); }
    </style>
</head>
<body class="container mt-4 mb-5">
    
    <nav class="navbar navbar-expand-lg navbar-light bg-white rounded-pill shadow-sm mb-4 px-4">
        <a class="navbar-brand fw-bold text-primary" href="/">🔙 Back to Dashboard</a>
    </nav>

    <div class="d-flex justify-content-between align-items-center mb-4">
        <h2 class="fw-bold text-dark mb-0">🏥 Ward & Bed Management</h2>
        <button class="btn btn-primary rounded-pill px-4">+ Add New Ward</button>
    </div>

    <div class="table-responsive table-custom">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
                <tr>
                    <th class="ps-4">Ward No</th>
                    <th>Type</th>
                    <th>Floor</th>
                    <th>Total Beds</th>
                    <th class="text-end pe-4">Available Beds</th>
                </tr>
            </thead>
            <tbody>
                <!-- Placeholder for wards, dynamic rendering goes here -->
                <tr>
                    <td class="ps-4 fw-bold text-primary">W-101</td>
                    <td><span class="badge bg-danger">ICU</span></td>
                    <td>1</td>
                    <td>10</td>
                    <td class="text-end pe-4 fw-bold text-success">2</td>
                </tr>
                <tr>
                    <td class="ps-4 fw-bold text-primary">W-205</td>
                    <td><span class="badge bg-primary">GENERAL</span></td>
                    <td>2</td>
                    <td>50</td>
                    <td class="text-end pe-4 fw-bold text-success">15</td>
                </tr>
            </tbody>
        </table>
    </div>

</body>
</html>

``

### src\main\resources\application.properties
``properties
# H2 In-Memory Database
spring.datasource.url=jdbc:h2:mem:hospitaldb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# H2 Console (accessible at /h2-console)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# JPA / Hibernate
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=false
spring.jpa.open-in-view=false

# Server
server.port=8080
``

### src\test\java\com\hospital\management_system\ManagementSystemApplicationTests.java
``java
package com.hospital.management_system;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ManagementSystemApplicationTests {

	@Test
	void contextLoads() {
	}

}

``

### pom.xml
``xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
	<modelVersion>4.0.0</modelVersion>
	<parent>
		<groupId>org.springframework.boot</groupId>
		<artifactId>spring-boot-starter-parent</artifactId>
		<version>2.7.18</version>
		<relativePath/> <!-- lookup parent from repository -->
	</parent>
	<groupId>com.hospital</groupId>
	<artifactId>management-system</artifactId>
	<version>0.0.1-SNAPSHOT</version>
	<name>management-system</name>
	<description>Hospital Management System</description>
	<properties>
		<java.version>1.8</java.version>
	</properties>
	<dependencies>
		<!-- Spring Web MVC (Thymeleaf templates) -->
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-web</artifactId>
		</dependency>

		<!-- Thymeleaf template engine -->
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-thymeleaf</artifactId>
		</dependency>

		<!-- Spring Data JPA -->
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-data-jpa</artifactId>
		</dependency>

		<!-- H2 in-memory database -->
		<dependency>
			<groupId>com.h2database</groupId>
			<artifactId>h2</artifactId>
			<scope>runtime</scope>
		</dependency>

		<!-- Lombok -->
		<dependency>
			<groupId>org.projectlombok</groupId>
			<artifactId>lombok</artifactId>
			<optional>true</optional>
		</dependency>

		<!-- Spring Boot Test -->
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-test</artifactId>
			<scope>test</scope>
		</dependency>
	</dependencies>

	<build>
		<plugins>
			<plugin>
				<groupId>org.springframework.boot</groupId>
				<artifactId>spring-boot-maven-plugin</artifactId>
				<configuration>
					<excludes>
						<exclude>
							<groupId>org.projectlombok</groupId>
							<artifactId>lombok</artifactId>
						</exclude>
					</excludes>
				</configuration>
			</plugin>
		</plugins>
	</build>

</project>

``

