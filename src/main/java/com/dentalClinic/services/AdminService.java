package com.dentalClinic.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.dentalClinic.entities.ClinicUser;
import com.dentalClinic.entities.Doctor;
import com.dentalClinic.entities.PatientInquiry;

public interface AdminService {

	// Dashboard analytics and filtered schedule
    Map<String, Object> getDashboardMetrics(LocalDate selectedDate);
    
    // Doctor Management
    List<Doctor> getAllDoctors();
    void addDoctorAccount(Doctor doctor);
    
    // Receptionist Management
    List<ClinicUser> getAllReceptionists();
    boolean addReceptionistAccount(ClinicUser clinicUser, String email);
    
    List<PatientInquiry> getRecentPatientInquiries();
    
    PatientInquiry getInquiryById(Long id);
    boolean sendInquiryReply(Long inquiryId, String replyMessage);
}
