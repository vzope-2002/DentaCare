package com.dentalClinic.services.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dentalClinic.entities.Appointment;
import com.dentalClinic.entities.Doctor;
import com.dentalClinic.entities.Invoice;
import com.dentalClinic.enums.AppointmentStatus;
import com.dentalClinic.repositories.AppointmentRepository;
import com.dentalClinic.repositories.DoctorRepository;
import com.dentalClinic.repositories.InvoiceRepository;
import com.dentalClinic.services.EmailService;
import com.dentalClinic.services.PdfService;
import com.dentalClinic.services.ReceptionistService;

@Service
public class ReceptionistServiceImpl implements ReceptionistService {

	@Autowired
	private AppointmentRepository appointmentRepository;
	
	@Autowired
	private DoctorRepository doctorRepository;
	
	@Autowired
	private InvoiceRepository invoiceRepository;
	
	@Autowired
	private EmailService emailService;
	
	@Autowired
	private PdfService pdfService;
	
	@Override
	public List<Appointment> getDailyAppointments(LocalDate date) {
		// TODO Auto-generated method stub
		return appointmentRepository.findByAppointmentDateOrderByAppointmentTimeAsc(date);
	}

	@Override
	public List<Doctor> getAllDoctors() {
		// TODO Auto-generated method stub
		return doctorRepository.findAll();
	}

	@Override
	public Appointment reassignDoctor(Long appointmentId, Long doctorId) {
		// TODO Auto-generated method stub
		Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
		
		if(appointmentOpt.isPresent()) {
			Appointment appointment = appointmentOpt.get();
			if(doctorId == null) {
				appointment.setDoctor(null);
			} else {
				doctorRepository.findById(doctorId).ifPresent(appointment::setDoctor);
			}
			return appointmentRepository.save(appointment);
		}
		return null;
	}

	@Override
	public Appointment updateAppointmentStatus(Long appointmentId, String newStatus) {
		// TODO Auto-generated method stub
		Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
		
		if(appointmentOpt.isPresent()) {
			Appointment appointment = appointmentOpt.get();
			appointment.setStatus(AppointmentStatus.valueOf(newStatus));
			return appointmentRepository.save(appointment);
		}
		return null;
	}
	
	

	@Override
	public String processCheckoutAndSendInvoice(Long appointmentId, Double amount, String paymentMode,
			String utrNumber) {
		// TODO Auto-generated method stub
		Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
		
		if(appointmentOpt.isPresent()) {
			Appointment appointment = appointmentOpt.get();
			appointment.setStatus(AppointmentStatus.COMPLETED);
			appointmentRepository.save(appointment);
			
			Invoice invoice = new Invoice();
			invoice.setAppointment(appointment);
			invoice.setAmount(amount);
			invoice.setPaymentMode(paymentMode);
			
			if("CASH".equals(paymentMode)) {
				invoice.setUtrNumber("CASH-PAYMENT");
			} else {
				invoice.setUtrNumber(utrNumber);
			}
			
			invoice.setPaymentDate(LocalDateTime.now());
			invoice = invoiceRepository.save(invoice);
			
			String subject = "Payment Receipt & Invoice - DentaCare Clinic";
            String body = "Dear " + appointment.getPatientName() + ",\n\nYour payment of ₹" + amount + " was successful. Please find your invoice attached.\n\nRegards,\nReception Desk";
            String filename = "Invoice_" + appointmentId + ".pdf";
            
            byte[] invoicePdf = pdfService.generateInvoicePdf(invoice);
            emailService.sendEmailWithAttachment(appointment.getPatientEmail(), subject, body, filename, invoicePdf);
            
            return "CASH".equals(paymentMode) ? "CASH" : utrNumber;
		}
		return null;
	}

}
