package com.dentalClinic.services.impl;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dentalClinic.entities.Appointment;
import com.dentalClinic.entities.Doctor;
import com.dentalClinic.entities.TreatmentItem;
import com.dentalClinic.enums.AppointmentStatus;
import com.dentalClinic.repositories.AppointmentRepository;
import com.dentalClinic.repositories.DoctorRepository;
import com.dentalClinic.repositories.TreatmentItemRepository;
import com.dentalClinic.services.DoctorService;

@Service
public class DoctorServiceImpl implements DoctorService {

	@Autowired
    private DoctorRepository doctorRepository;
    
    @Autowired
    private AppointmentRepository appointmentRepository;
    
    @Autowired
    private TreatmentItemRepository treatmentItemRepository;
	
	@Override
	public Doctor getDoctorByEmail(String email) {
		// TODO Auto-generated method stub
		return doctorRepository.findByEmail(email);
	}

	@Override
	public List<Appointment> getDailySchedule(Doctor doctor, LocalDate date) {
		// TODO Auto-generated method stub
		// Define the only statuses the doctor should care about
        List<AppointmentStatus> activeStatuses = Arrays.asList(
                AppointmentStatus.SCHEDULED, 
                AppointmentStatus.CHECKED_IN
        );
		return appointmentRepository.findByDoctorAndAppointmentDateAndStatusInOrderByAppointmentTimeAsc(doctor, date, activeStatuses);
	}

	@Override
	public List<TreatmentItem> getAllTreatments() {
		// TODO Auto-generated method stub
		return treatmentItemRepository.findAll();
	}

	@Override
	public List<Doctor> getAllDoctors() {
		// TODO Auto-generated method stub
		return doctorRepository.findAll();
	}

}
