package com.dentalClinic.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dentalClinic.entities.Prescription;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

	Optional<Prescription> findByAppointmentId(Long appointmentId);
}
