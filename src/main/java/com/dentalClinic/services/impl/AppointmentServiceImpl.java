package com.dentalClinic.services.impl;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dentalClinic.entities.Appointment;
import com.dentalClinic.entities.DentalService;
import com.dentalClinic.repositories.AppointmentRepository;
import com.dentalClinic.repositories.DentalServiceRepository;
import com.dentalClinic.services.AppointmentService;
import com.dentalClinic.services.EmailService;

@Service
public class AppointmentServiceImpl implements AppointmentService {

	@Autowired
	private AppointmentRepository appointmentRepository;
	
	@Autowired
	private DentalServiceRepository serviceRepository;
	
	@Autowired
	private EmailService emailService;
	
	@Override
	public boolean scheduleAppointment(Appointment appointment, Long serviceId) {
		LocalDate appointmentDate = appointment.getAppointmentDate();
		LocalTime appointmentTime = appointment.getAppointmentTime();
		LocalDate today = LocalDate.now();
		LocalTime currentTime = LocalTime.now();
		
		if(appointmentDate.isBefore(today) || appointmentDate.isAfter(today.plusMonths(1))) {
			return false;
		}
		
		if (appointmentDate.equals(today) && appointmentTime.isBefore(currentTime)) {
            return false;
        }
		
		DayOfWeek day = appointmentDate.getDayOfWeek();
		boolean isValidTime = false;
		
		if(day == DayOfWeek.SUNDAY) {
			if(!appointmentTime.isBefore(LocalTime.of(10, 0)) && !appointmentTime.isAfter(LocalTime.of(14, 0))) {
				isValidTime = true;
			}
		}else {
			if(!appointmentTime.isBefore(LocalTime.of(9, 0)) && !appointmentTime.isAfter(LocalTime.of(19, 0))) {
				isValidTime = true;
			}
		}
		
		if(!isValidTime) {
			return false;
		}
		
		DentalService selectedService = serviceRepository.findById(serviceId).orElse(null);
		if (selectedService == null) {
			return false;
		}
		appointment.setDentalService(selectedService);
		
		appointmentRepository.save(appointment);
		emailService.sendAppointmentConfirmation(appointment);
		return true;
	}

	@Override
	public List<Appointment> getAllAppointments() {
		return appointmentRepository.findAll();
	}

}
