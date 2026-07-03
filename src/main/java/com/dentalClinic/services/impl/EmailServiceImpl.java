package com.dentalClinic.services.impl;

import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.dentalClinic.entities.Appointment;
import com.dentalClinic.services.EmailService;

import jakarta.mail.internet.MimeMessage;

@Service
public class EmailServiceImpl implements EmailService {

	@Autowired
	private JavaMailSender mailSender;
	
	@Value("${spring.mail.username}")
	private String senderEmail;
	
	@Async
	@Override
	public void sendAppointmentConfirmation(Appointment appointment) {
		// TODO Auto-generated method stub
		try {
			SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
			
			simpleMailMessage.setFrom(senderEmail);
			simpleMailMessage.setTo(appointment.getPatientEmail());
			simpleMailMessage.setSubject("Appointment confirmed - DentaCare clinic");
			
			DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMM, yyyy");
			DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");
			
			String prettyDate = appointment.getAppointmentDate().format(dateFormatter);
			String prettyTime = appointment.getAppointmentTime().format(timeFormatter);
			
			String emailBody = "Dear " + appointment.getPatientName() + ",\n\n"
			        + "Your appointment has been successfully scheduled.\n\n"
			        + "--- Booking Details ---\n"
			        + "Treatment: " + appointment.getDentalService().getServiceName() + "\n"
			        + "Date: " + prettyDate + "\n"
			        + "Time: " + prettyTime + "\n\n"
			        + "If you need to reschedule, please call us at +91 22 2600 1234.\n\n"
			        + "Warm regards,\n"
			        + "The DentaCare Team";
			
			simpleMailMessage.setText(emailBody);
			
			mailSender.send(simpleMailMessage);
			System.out.println("Confirmation email sent successfully to " + appointment.getPatientEmail());
			
		} catch (Exception e) {
			System.err.println("Failed to send email: " + e.getMessage());
		}
	}
	
	@Async
	@Override
	public void sendSimpleEmail(String toEmail, String subject, String body) {
		try {
			SimpleMailMessage message = new SimpleMailMessage();
			
			message.setFrom(senderEmail); // Uses the same sender email you already configured
			message.setTo(toEmail);
			message.setSubject(subject);
			message.setText(body);
			
			mailSender.send(message);
			System.out.println("System email sent successfully to " + toEmail);
			
		} catch (Exception e) {
			System.err.println("Failed to send system email: " + e.getMessage());
		}
	}

	@Async
	@Override
    public void sendEmailWithAttachment(String toEmail, String subject, String body, String attachmentFilename, byte[] pdfAttachment) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            
            helper.setFrom(senderEmail);
            helper.setTo(toEmail);
            
            // Injecting the dynamic strings!
            helper.setSubject(subject);
            helper.setText(body);
            helper.addAttachment(attachmentFilename, new ByteArrayResource(pdfAttachment));
            
            mailSender.send(message);
            System.out.println("✅ Email with attachment (" + attachmentFilename + ") sent successfully to: " + toEmail);
            
        } catch (Exception e) {
            System.err.println("❌ Failed to send email with attachment: " + e.getMessage());
        }
    }

}
