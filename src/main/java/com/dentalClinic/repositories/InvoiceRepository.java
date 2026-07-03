package com.dentalClinic.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dentalClinic.entities.Invoice;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

	Optional<Invoice> findByAppointmentId(Long appointmentId);
}
