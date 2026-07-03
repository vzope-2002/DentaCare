package com.dentalClinic.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ContactFormDTO {

	@NotBlank(message = "Please enter your full name.")
    @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters.")
	private String name;
	
	@NotBlank(message = "Email address is required.")
    @Email(message = "Please enter a valid email format (e.g., name@example.com).")
    private String email;
	
	@NotBlank(message = "Subject cannot be empty.")
    private String subject;
	
	@NotBlank(message = "Please write a message so we know how to help.")
    @Size(min = 10, max = 1000, message = "Message must be at least 10 characters long.")
    private String message;
    
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getSubject() {
		return subject;
	}
	public void setSubject(String subject) {
		this.subject = subject;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}
}
