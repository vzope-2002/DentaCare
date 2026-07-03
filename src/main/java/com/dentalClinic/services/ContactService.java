package com.dentalClinic.services;

public interface ContactService {

	boolean processAndSendContactForm(String name, String email, String subject, String message);
}
