package com.hospital.management_system.controller;

import com.hospital.management_system.model.*;
import com.hospital.management_system.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpSession;
import java.util.List;

@Controller
public class HospitalController {

    @Autowired private PatientRepository patientRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private Invoicerepository invoiceRepo;
    @Autowired private WardRepository wardRepo;
    @Autowired private EquipmentRepository equipmentRepo;
    @Autowired private LabfacilityRepository labRepo;
    @Autowired private Treatmentrepository treatmentRepo;


    // ─── Utility: session guard ────────────────────────────────────────────────
    private boolean notLoggedIn(HttpSession session) {
        return session.getAttribute("role") == null;
    }

    // ─── 1. ROOT ───────────────────────────────────────────────────────────────
    @GetMapping("/")
    public String root() { return "redirect:/login"; }

    // ─── 2. LOGIN ──────────────────────────────────────────────────────────────
    @GetMapping("/login")
    public String login(HttpSession session) {
        if (session.getAttribute("role") != null) {
            return redirectByRole((String) session.getAttribute("role"));
        }
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam(name = "selectedRole", required = false) String selectedRole,
            HttpSession session,
            Model model) {

        return userRepo.findByUsername(username)
            .map(user -> {
                if (!user.getPasswordHash().equals(password)) {
                    model.addAttribute("error", "Invalid credentials. Please check your username and password.");
                    return "login";
                }
                if (!user.isActive()) {
                    model.addAttribute("error", "Your account is inactive. Contact administrator.");
                    return "login";
                }
                // Store session attributes
                session.setAttribute("role",     user.getRole());
                session.setAttribute("userName", user.getFullName());
                session.setAttribute("userId",   user.getUserId());
                return redirectByRole(user.getRole());
            })
            .orElseGet(() -> {
                model.addAttribute("error", "No account found with that username. Please register first.");
                return "login";
            });
    }

    private String redirectByRole(String role) {
        if (role == null) return "redirect:/login";
        switch (role) {
            case "ADMIN":         return "redirect:/dashboard/admin";
            case "DOCTOR":        return "redirect:/dashboard/doctor";
            case "CLERK":         return "redirect:/dashboard/clerk";
            case "LAB_PERSONNEL": return "redirect:/dashboard/lab";
            default:              return "redirect:/dashboard/doctor";
        }
    }

    // ─── 3. REGISTRATION ───────────────────────────────────────────────────────
    @GetMapping("/register-user")
    public String showRegistration() { return "register-user"; }

    @PostMapping("/register-user")
    public String registerUser(@ModelAttribute User user) {
        user.setActive(true);
        userRepo.save(user);
        return "redirect:/login?registered=true";
    }

    // ─── 4. LOGOUT ─────────────────────────────────────────────────────────────
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    // ─── 5. LEGACY DASHBOARD (backward compat) ─────────────────────────────────
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session) {
        if (notLoggedIn(session)) return "redirect:/login";
        return redirectByRole((String) session.getAttribute("role"));
    }

    // ─── 6. ADMIN DASHBOARD ────────────────────────────────────────────────────
    @GetMapping("/dashboard/admin")
    public String adminDashboard(HttpSession session, Model model) {
        if (notLoggedIn(session)) return "redirect:/login";
        if (!"ADMIN".equals(session.getAttribute("role"))) return "redirect:/login";

        List<Patient> patients = patientRepo.findAll();
        long admittedCount  = patients.stream().filter(p -> "ADMITTED".equals(p.getStatus())).count();
        long treatedCount   = patients.stream().filter(p -> "TREATED".equals(p.getStatus())).count();
        double totalRevenue = patients.stream().mapToDouble(Patient::getBillAmount).sum();

        model.addAttribute("totalPatients",  patients.size());
        model.addAttribute("admittedCount",  admittedCount);
        model.addAttribute("treatedCount",   treatedCount);
        model.addAttribute("totalRevenue",   totalRevenue);
        model.addAttribute("totalWards",     wardRepo.count());
        model.addAttribute("totalEquipment", equipmentRepo.count());
        model.addAttribute("totalLab",       labRepo.count());
        model.addAttribute("totalStaff",     userRepo.count());
        model.addAttribute("recentPatients", patients.size() > 5 ? patients.subList(patients.size() - 5, patients.size()) : patients);
        return "admin-dashboard";
    }

    // ─── 7. DOCTOR DASHBOARD ───────────────────────────────────────────────────
    @GetMapping("/dashboard/doctor")
    public String doctorDashboard(HttpSession session, Model model) {
        if (notLoggedIn(session)) return "redirect:/login";
        if (!"DOCTOR".equals(session.getAttribute("role"))) return "redirect:/login";

        List<Patient> all       = patientRepo.findAll();
        List<Patient> pending   = all.stream().filter(p -> "ADMITTED".equals(p.getStatus()) || "UNDER_TREATMENT".equals(p.getStatus()))
                                              .collect(java.util.stream.Collectors.toList());
        long treatedCount       = all.stream().filter(p -> "TREATED".equals(p.getStatus())).count();
        long dischargedCount    = all.stream().filter(p -> "DISCHARGED".equals(p.getStatus())).count();

        model.addAttribute("pendingPatients",  pending);
        model.addAttribute("pendingCount",     pending.size());
        model.addAttribute("treatedCount",     treatedCount);
        model.addAttribute("dischargedCount",  dischargedCount);
        model.addAttribute("totalPatients",    all.size());
        return "doctor-dashboard";
    }

    // ─── 8. CLERK DASHBOARD ────────────────────────────────────────────────────
    @GetMapping("/dashboard/clerk")
    public String clerkDashboard(HttpSession session, Model model) {
        if (notLoggedIn(session)) return "redirect:/login";
        if (!"CLERK".equals(session.getAttribute("role"))) return "redirect:/login";

        List<Patient> all      = patientRepo.findAll();
        long inpatients        = all.stream().filter(p -> "INPATIENT".equals(p.getPatientType())).count();
        long outpatients       = all.stream().filter(p -> "OUTPATIENT".equals(p.getPatientType())).count();
        long pendingInvoices   = invoiceRepo.findAll().stream()
                                            .filter(i -> !"PAID".equals(i.getPaymentStatus())).count();

        model.addAttribute("patients",      all);
        model.addAttribute("totalPatients", all.size());
        model.addAttribute("inpatients",    inpatients);
        model.addAttribute("outpatients",   outpatients);
        model.addAttribute("pendingInvoices", pendingInvoices);
        return "clerk-dashboard";
    }

    // ─── 9. LAB DASHBOARD ──────────────────────────────────────────────────────
    @GetMapping("/dashboard/lab")
    public String labDashboard(HttpSession session, Model model) {
        if (notLoggedIn(session)) return "redirect:/login";
        if (!"LAB_PERSONNEL".equals(session.getAttribute("role"))) return "redirect:/login";

        model.addAttribute("labFacilities",   labRepo.findAll());
        model.addAttribute("totalLab",        labRepo.count());
        model.addAttribute("totalEquipment",  equipmentRepo.count());
        model.addAttribute("equipmentList",   equipmentRepo.findAll());
        return "lab-dashboard";
    }

    // ─── 10. PATIENT REGISTRATION (Clerk action) ───────────────────────────────
    @PostMapping("/register")
    public String registerPatient(@ModelAttribute Patient patient, HttpSession session) {
        if (notLoggedIn(session)) return "redirect:/login";
        patient.setStatus("ADMITTED");
        patientRepo.save(patient);
        return "redirect:/dashboard/clerk";
    }

    // ─── 11. DOCTOR TREATMENT ──────────────────────────────────────────────────
    @GetMapping("/doctor/{id}")
    public String doctorView(@PathVariable Long id, HttpSession session, Model model) {
        if (notLoggedIn(session)) return "redirect:/login";
        patientRepo.findById(id).ifPresent(p -> model.addAttribute("patient", p));
        return "doctor";
    }

    @PostMapping("/doctor/treat")
    public String treatPatient(
            @RequestParam Long patientId,
            @RequestParam String treatment,
            @RequestParam String medicines,
            HttpSession session) {
        if (notLoggedIn(session)) return "redirect:/login";
        patientRepo.findById(patientId).ifPresent(p -> {
            p.setTreatment(treatment);
            p.setMedicines(medicines);
            p.setStatus("TREATED");
            patientRepo.save(p);
        });
        return "redirect:/dashboard/doctor";
    }

    // ─── 12. ADMIN — SUPPORTING MODULES ────────────────────────────────────────
    @GetMapping("/users")
    public String listUsers(HttpSession session, Model model) {
        if (notLoggedIn(session)) return "redirect:/login";
        model.addAttribute("users", userRepo.findAll());
        return "users";
    }

    @GetMapping("/wards")
    public String listWards(HttpSession session, Model model) {
        if (notLoggedIn(session)) return "redirect:/login";
        model.addAttribute("wards", wardRepo.findAll());
        return "wards";
    }

    @PostMapping("/wards/add")
    public String addWard(@ModelAttribute Ward ward, HttpSession session) {
        if (notLoggedIn(session)) return "redirect:/login";
        wardRepo.save(ward);
        return "redirect:/wards";
    }

    @GetMapping("/equipment")
    public String listEquipment(HttpSession session, Model model) {
        if (notLoggedIn(session)) return "redirect:/login";
        model.addAttribute("equipmentList", equipmentRepo.findAll());
        return "equipment";
    }

    @PostMapping("/equipment/add")
    public String addEquipment(@ModelAttribute Equipment equipment, HttpSession session) {
        if (notLoggedIn(session)) return "redirect:/login";
        equipmentRepo.save(equipment);
        return "redirect:/equipment";
    }

    @GetMapping("/lab")
    public String listLab(HttpSession session, Model model) {
        if (notLoggedIn(session)) return "redirect:/login";
        model.addAttribute("labFacilities", labRepo.findAll());
        return "lab";
    }

    @PostMapping("/lab/add")
    public String addLabFacility(
            @RequestParam String testCode,
            @RequestParam String testName,
            @RequestParam String description,
            @RequestParam double cost,
            @RequestParam(required = false, defaultValue = "false") boolean available,
            HttpSession session) {
        if (notLoggedIn(session)) return "redirect:/login";
        
        Labfacility lab = new Labfacility();
        lab.setTestCode(testCode);
        lab.setTestName(testName);
        lab.setDescription(description);
        lab.setCost(cost);
        lab.setAvailable(available);
        labRepo.save(lab);
        
        return "redirect:/lab";
    }

    @GetMapping("/invoices")
    public String listInvoices(HttpSession session, Model model) {
        if (notLoggedIn(session)) return "redirect:/login";
        model.addAttribute("invoices", invoiceRepo.findAll());
        model.addAttribute("patients", patientRepo.findAll());
        return "invoices";
    }

    @PostMapping("/invoices/generate")
    public String generateInvoice(
            @RequestParam Long patientId,
            @RequestParam double totalAmount,
            @RequestParam double discount,
            @RequestParam String paymentMode,
            @RequestParam String paymentStatus,
            HttpSession session) {
        if (notLoggedIn(session)) return "redirect:/login";
        
        patientRepo.findById(patientId).ifPresent(p -> {
            Invoice inv = new Invoice();
            inv.setPatientId(p.getPatientId());
            inv.setPatientName(p.getPatientName());
            inv.setInvoiceDate(new java.sql.Date(System.currentTimeMillis()));
            inv.setTotalAmount(totalAmount);
            inv.setDiscount(discount);
            double net = totalAmount - discount;
            inv.setNetAmount(net);
            inv.setPaymentMode(paymentMode);
            inv.setPaymentStatus(paymentStatus);
            invoiceRepo.save(inv);
            
            // update patient bill amount
            p.setBillAmount(p.getBillAmount() + net);
            patientRepo.save(p);
        });
        
        return "redirect:/invoices";
    }

    @GetMapping("/reports")
    public String reports(HttpSession session, Model model) {
        if (notLoggedIn(session)) return "redirect:/login";
        List<Patient> patients = patientRepo.findAll();
        model.addAttribute("patients",      patients);
        model.addAttribute("total",         patients.size());
        model.addAttribute("treatedCount",  patients.stream().filter(p -> "TREATED".equals(p.getStatus())).count());
        model.addAttribute("revenue",       patients.stream().mapToDouble(Patient::getBillAmount).sum());
        return "reports";
    }
}