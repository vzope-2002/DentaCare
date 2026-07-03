package com.dentalClinic.services;

import java.time.LocalDate;
import java.util.List;

import com.dentalClinic.entities.Appointment;
import com.dentalClinic.entities.Doctor;

public interface ReceptionistService {

	// Dashboard Data
    List<Appointment> getDailyAppointments(LocalDate date);
    List<Doctor> getAllDoctors();
    
    // Actions
    Appointment reassignDoctor(Long appointmentId, Long doctorId);
    Appointment updateAppointmentStatus(Long appointmentId, String newStatus);
    
    // The massive checkout & email logic
    String processCheckoutAndSendInvoice(Long appointmentId, Double amount, String paymentMode, String utrNumber);
}
