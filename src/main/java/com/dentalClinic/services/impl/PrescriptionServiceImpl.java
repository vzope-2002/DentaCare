package com.dentalClinic.services.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dentalClinic.entities.Appointment;
import com.dentalClinic.entities.Prescription;
import com.dentalClinic.entities.PrescriptionItems;
import com.dentalClinic.repositories.AppointmentRepository;
import com.dentalClinic.repositories.PrescriptionRepository;
import com.dentalClinic.services.EmailService;
import com.dentalClinic.services.PdfService;
import com.dentalClinic.services.PrescriptionService;

@Service
public class PrescriptionServiceImpl implements PrescriptionService {

	@Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;
    
    @Autowired
    private PdfService pdfService;
    
    @Autowired
    private EmailService emailService;
	
	@Override
	public Prescription getOrCreatePrescription(Long appointmentId) {
		return prescriptionRepository.findByAppointmentId(appointmentId)
				.orElseGet(() ->{
					Appointment appointment = appointmentRepository.findById(appointmentId)
							.orElseThrow(() -> new IllegalArgumentException("Invalid appointment Id"));
					
					Prescription blankPrescription = new Prescription();
					blankPrescription.setAppointment(appointment);
					return blankPrescription;
				});
          
	}

	@Override
	public void processAndSavePrescription(Long appointmentId, String advice, 
			List<String> medicineNames, List<String> dosages, 
			List<String> frequencies, List<String> durations) {
		
		Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid appointment ID"));
        
        Prescription prescription = getOrCreatePrescription(appointmentId);
        
        prescription.setAppointment(appointment);
        prescription.setAdvice(advice);
        prescription.setPrescribedAt(LocalDateTime.now());
        
        // Clear old medicines if editing
        prescription.getItems().clear();
        
        // Safely loop through the arrays and build the Detail records
        if (medicineNames != null) {
            for (int i = 0; i < medicineNames.size(); i++) {
                if (medicineNames.get(i).trim().isEmpty()) continue;
                
                PrescriptionItems item = new PrescriptionItems();
                item.setMedicineName(medicineNames.get(i));
                
                // Prevent IndexOutOfBounds if arrays mismatch
                item.setDosage(dosages != null && i < dosages.size() ? dosages.get(i) : "");
                item.setFrequency(frequencies != null && i < frequencies.size() ? frequencies.get(i) : "");
                item.setDuration(durations != null && i < durations.size() ? durations.get(i) : "");
                
                prescription.addItem(item); 
            }
        }
        
        prescriptionRepository.save(prescription);

	}

	@Override
	public Prescription getPrescriptionForDownload(Long appointmentId) {
		// TODO Auto-generated method stub
		return prescriptionRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new RuntimeException("Prescription not found for this appointment"));
	}

	@Override
	public void generateAndEmailPrescription(Long appointmentId) {
		// 1. Fetch data
        Prescription prescription = getPrescriptionForDownload(appointmentId);
        
        // 2. Generate PDF
        byte[] pdfBytes = pdfService.generatePrescriptionPdf(prescription);
        
        // 3. Build Email Details safely
        String patientEmail = prescription.getAppointment().getPatientEmail();
        String patientName = prescription.getAppointment().getPatientName();
        
        String docName = "Doctor";
        if (prescription.getAppointment().getDoctor() != null) {
            docName = prescription.getAppointment().getDoctor().getName();
        }
        
        String subject = "Your Dental Prescription - DentaCare Clinic";
        String body = "Dear " + patientName + ",\n\nPlease find your official digital prescription attached.\n\nRegards,\n" + docName;
        String filename = "Prescription_" + appointmentId + ".pdf";
        
        // 4. Send Email
        emailService.sendEmailWithAttachment(patientEmail, subject, body, filename, pdfBytes);
    }

}
