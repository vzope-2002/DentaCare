package com.dentalClinic.services;

import java.util.List;

import com.dentalClinic.entities.Appointment;

public interface AppointmentService {

	public boolean scheduleAppointment(Appointment appointment, Long serviceId);
	public List<Appointment> getAllAppointments();
}
