package com.dentalClinic.controllers;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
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
import com.dentalClinic.entities.Prescription;
import com.dentalClinic.entities.TreatmentItem;
import com.dentalClinic.services.DoctorService;
import com.dentalClinic.services.PdfService;
import com.dentalClinic.services.PrescriptionService;
import com.dentalClinic.services.TreatmentService;

@Controller
@RequestMapping("/doctor")
public class DoctorController {
	
	@Autowired
	private DoctorService doctorService;
	
	@Autowired
	private TreatmentService treatmentService;
	
	@Autowired
	private PdfService pdfService;
	
	@Autowired
	private PrescriptionService prescriptionService;
	
	@GetMapping("/dashboard")
	public String doctorDashboard(
			@RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate selectedDate,
            Model model, Principal principal) {
				
		Doctor currentDoctor = doctorService.getDoctorByEmail(principal.getName());
		
		if(currentDoctor != null) {
			if (selectedDate == null) {
                selectedDate = LocalDate.now();
            }
			
			List<Appointment> dailySchedule = doctorService.getDailySchedule(currentDoctor, selectedDate);
			List<TreatmentItem> allTreatments = doctorService.getAllTreatments();
			
			model.addAttribute("doctor", currentDoctor);
			model.addAttribute("appointments", dailySchedule);
			model.addAttribute("selectedDate", selectedDate);
			model.addAttribute("treatmentCatalog", allTreatments);
		}
		return "doctor/dashboard";
	}
	
	@PostMapping("/save-treatments")
	public String saveTreatments(
			@RequestParam("appointmentId") Long appointmentId,
			@RequestParam(value = "treatmentIds", required = false) List<Long> treatmentIds) {
		
		boolean isSuccess = treatmentService.processAndSaveTreatments(appointmentId, treatmentIds);
		return "redirect:/doctor/dashboard?" + (isSuccess ? "treatmentSaved" : "error");
	}
	
	@GetMapping("/prescription/{appointmentId}")
    public String writePrescription(@PathVariable Long appointmentId, Model model) {
        
        // Controller delegates the fetching logic to the Service
        Prescription prescription = prescriptionService.getOrCreatePrescription(appointmentId);
        
        model.addAttribute("appointment", prescription.getAppointment());
        model.addAttribute("prescription", prescription);
        
        return "doctor/prescription"; 
    }
	
	// 3. SAVE THE DATA
    @PostMapping("/prescription/save")
    public String savePrescription(
            @RequestParam("appointmentId") Long appointmentId,
            @RequestParam(value = "advice", required = false) String advice,
            @RequestParam(value = "medicineName", required = false) List<String> medicineNames,
            @RequestParam(value = "dosage", required = false) List<String> dosages,
            @RequestParam(value = "frequency", required = false) List<String> frequencies,
            @RequestParam(value = "duration", required = false) List<String> durations) {
        
        // Controller simply passes the raw arrays to the Service and gets out of the way!
        prescriptionService.processAndSavePrescription(appointmentId, advice, medicineNames, dosages, frequencies, durations);
        
        return "redirect:/doctor/prescription/" + appointmentId + "?prescriptionSaved=true";
    }
    
    // 4. DOWNLOAD THE PDF
    @GetMapping("/prescription/download/{appointmentId}")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long appointmentId) {
        
        // Get the validated data from the Prescription Service
        Prescription prescription = prescriptionService.getPrescriptionForDownload(appointmentId);

        // Pass it to the PDF Service
        byte[] pdfBytes = pdfService.generatePrescriptionPdf(prescription);

        // Setup the HTTP download headers (This IS the Controller's actual job)
        HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "Prescription_" + appointmentId + ".pdf");

        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }
    
    @GetMapping("/prescription/email/{appointmentId}")
    public String emailPrescription(@PathVariable Long appointmentId) {
        
        prescriptionService.generateAndEmailPrescription(appointmentId);
        
        // Redirect back to the UI with an email success flag
        return "redirect:/doctor/prescription/" + appointmentId + "?emailSuccess=true";
    }
}
