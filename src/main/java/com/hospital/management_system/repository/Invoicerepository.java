package com.hospital.management_system.repository;

import com.hospital.management_system.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface Invoicerepository extends JpaRepository<Invoice, Long> {
    // Now that 'patientId' exists in the Entity, this will work!
    List<Invoice> findByPatientIdOrderByInvoiceDateDesc(Long patientId);
}