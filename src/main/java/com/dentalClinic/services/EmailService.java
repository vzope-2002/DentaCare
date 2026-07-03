package com.dentalClinic.services;

import com.dentalClinic.entities.Appointment;

public interface EmailService {

	public void sendSimpleEmail(String toEmail, String subject, String body);
	
	public void sendAppointmentConfirmation(Appointment appointment);
	
	public void sendEmailWithAttachment(String toEmail, String subject, String body, String attachmentFilename, byte[] pdfAttachment);
}
