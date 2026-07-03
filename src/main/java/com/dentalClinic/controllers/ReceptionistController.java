package com.dentalClinic.controllers;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.dentalClinic.entities.Appointment;
import com.dentalClinic.entities.Doctor;
import com.dentalClinic.entities.Invoice;
import com.dentalClinic.entities.Prescription;
import com.dentalClinic.enums.AppointmentStatus;
import com.dentalClinic.repositories.AppointmentRepository;
import com.dentalClinic.repositories.DoctorRepository;
import com.dentalClinic.repositories.InvoiceRepository;
import com.dentalClinic.services.EmailService;
import com.dentalClinic.services.InvoiceService;
import com.dentalClinic.services.PdfService;
import com.dentalClinic.services.ReceptionistService;

@Controller
@RequestMapping("/receptionist")
public class ReceptionistController {

	@Autowired
	private ReceptionistService receptionistService;
	
	@Autowired
	private InvoiceService invoiceService;
	
	@Autowired
	private PdfService pdfService;
	
	@GetMapping("/dashboard")
	public String receptionistDashboard(
			@RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate selectedDate,
            Model model) {
		
		// Default to today if no date is picked
        if (selectedDate == null) {
            selectedDate = LocalDate.now();
        }
        
     // NEW repository method to find ALL appointments for a date, regardless of doctor
        List<Appointment> dailyAppointments = receptionistService.getDailyAppointments(selectedDate);
        List<Doctor> allDoctors = receptionistService.getAllDoctors();

        model.addAttribute("appointments", dailyAppointments);
        model.addAttribute("allDoctors", allDoctors);
        model.addAttribute("selectedDate", selectedDate);

        return "receptionist/dashboard";
	}
	
	@PostMapping("/reassign")
    public String reassignDoctor(
            @RequestParam("appointmentId") Long appointmentId,
            @RequestParam(value = "doctorId", required = false) Long doctorId) {
        
		// 1. Find the appointment in the database
        Appointment updatedAppointment = receptionistService.reassignDoctor(appointmentId, doctorId);
        
        if (updatedAppointment != null) {
        	 return "redirect:/receptionist/dashboard?date=" + updatedAppointment.getAppointmentDate();
        }
        // Fallback if the appointment somehow didn't exist
        return "redirect:/receptionist/dashboard?error=true";
    }
	
	@PostMapping("/update-status")
    public String updateAppointmentStatus(
            @RequestParam("appointmentId") Long appointmentId,
            @RequestParam("newStatus") String newStatus) { 
	
		Appointment updatedAppointment = receptionistService.updateAppointmentStatus(appointmentId, newStatus);
		
		if(updatedAppointment != null) {
			return "redirect:/receptionist/dashboard?date=" + updatedAppointment.getAppointmentDate();
		}
		return "redirect:/receptionist/dashboard?error=true";
	}
	
	@PostMapping("/process-checkout")
    public String processCheckout(
            @RequestParam("appointmentId") Long appointmentId,
            @RequestParam("amount") Double amount,
            @RequestParam("paymentMode") String paymentMode,
            @RequestParam(value = "utrNumber", required = false) String utrNumber) { // MAKE IT OPTIONAL
        
        String bannerData = receptionistService.processCheckoutAndSendInvoice(appointmentId, amount, paymentMode, utrNumber);
        
        if (bannerData != null) {
        	return "redirect:/receptionist/dashboard?checkout=success&utr=" + bannerData;
        }
        return "redirect:/receptionist/dashboard?error=true";
    }

	@GetMapping("/invoice/download/{appointmentId}")
	public ResponseEntity<byte[]> downloadPdf(@PathVariable Long appointmentId) {
		// Get the validated data from the Prescription Service
		Invoice invoice = invoiceService.getPrescriptionForDownload(appointmentId);

		// Pass it to the PDF Service
		byte[] pdfBytes = pdfService.generateInvoicePdf(invoice);

		// Setup the HTTP download headers (This IS the Controller's actual job)
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_PDF);
		headers.setContentDispositionFormData("attachment", "Invoice_" + appointmentId + ".pdf");

		return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
	}
}
