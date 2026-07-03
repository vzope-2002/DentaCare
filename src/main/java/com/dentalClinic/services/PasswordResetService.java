package com.dentalClinic.services;

public interface PasswordResetService {

	public boolean generateAndSendOtp(String email);
	
	public boolean verifyOtpAndUpdatePassword(String email, String otp, String newPassword);
	
	boolean verifyOtp(String email, String otp);
	
}
