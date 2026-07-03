package com.dentalClinic.services;

import java.util.List;

import com.dentalClinic.entities.Prescription;

public interface PrescriptionService {

	// Fetch an existing prescription, or return a new empty one if it doesn't exist
    Prescription getOrCreatePrescription(Long appointmentId);
    
    // Process the raw arrays from the HTML form and save the Master-Detail data
    void processAndSavePrescription(Long appointmentId, String advice, 
                                    List<String> medicineNames, List<String> dosages, 
                                    List<String> frequencies, List<String> durations);
    
    // Fetch a prescription strictly for PDF downloading (throws error if missing)
    Prescription getPrescriptionForDownload(Long appointmentId);
    
    void generateAndEmailPrescription(Long appointmentId);
}
