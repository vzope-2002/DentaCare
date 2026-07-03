package com.dentalClinic.repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dentalClinic.entities.Appointment;
import com.dentalClinic.entities.Doctor;
import com.dentalClinic.enums.AppointmentStatus;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

	public List<Appointment> findByDoctor(Doctor doctor);
	
	public List<Appointment> findByDoctorAndAppointmentDateOrderByAppointmentTimeAsc(Doctor doctor, LocalDate date);

	public List<Appointment> findByAppointmentDateOrderByAppointmentTimeAsc(LocalDate selectedDate);
	
	// Find by Doctor, Date, and a List of Specific Statuses
    List<Appointment> findByDoctorAndAppointmentDateAndStatusInOrderByAppointmentTimeAsc(
            Doctor doctor, LocalDate date, List<AppointmentStatus> statuses);
    
    boolean existsByPatientEmail(String patientEmail);
}
