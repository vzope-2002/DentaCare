package com.dentalClinic.services;

import java.time.LocalDate;
import java.util.List;

import com.dentalClinic.entities.Appointment;
import com.dentalClinic.entities.Doctor;
import com.dentalClinic.entities.TreatmentItem;

public interface DoctorService {

	Doctor getDoctorByEmail(String email);
    List<Appointment> getDailySchedule(Doctor doctor, LocalDate date);
    List<TreatmentItem> getAllTreatments();
    List<Doctor> getAllDoctors();
}
