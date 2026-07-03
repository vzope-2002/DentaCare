package com.dentalClinic.services.impl;

import java.util.Optional;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dentalClinic.entities.ClinicUser;
import com.dentalClinic.entities.PasswordResetToken;
import com.dentalClinic.repositories.ClinicUserRepository;
import com.dentalClinic.repositories.PasswordResetTokenRepository;
import com.dentalClinic.services.EmailService;
import com.dentalClinic.services.PasswordResetService;

@Service
public class PasswordResetServiceImpl implements PasswordResetService {

	@Autowired
	private ClinicUserRepository clinicUserRepository;
	
	@Autowired
	private PasswordResetTokenRepository passwordResetTokenRepository;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
    private EmailService emailService;
	
	@Transactional
	@Override
	public boolean generateAndSendOtp(String email) {
		// TODO Auto-generated method stub
		Optional<ClinicUser> userOpt = clinicUserRepository.findByUsername(email);
		
		if (userOpt.isEmpty()) {
            return false;
        }
        
        ClinicUser user = userOpt.get();
        
        String otp = String.format("%06d", new Random().nextInt(999999));
        
        PasswordResetToken resetToken = passwordResetTokenRepository.findByUser(user).orElse(new PasswordResetToken());
        resetToken.setUser(user);
        resetToken.setOtp(otp);
        resetToken.setExpiryDateTo15Minutes();
        passwordResetTokenRepository.save(resetToken);
        
        String subject = "DentaCare - Password Reset OTP";
        String body = "Hello,\n\n"
                    + "We received a request to reset the password for your DentaCare staff account.\n\n"
                    + "Your One-Time Password (OTP) is:\n"
                    + "👉  " + otp + "  👈\n\n"
                    + "This code will expire in 15 minutes. If you did not request this reset, please ignore this email and your password will remain unchanged.\n\n"
                    + "Best regards,\nDentaCare Security Team";
        
        // Use the same method you used for the Admin 'Welcome' emails
        emailService.sendSimpleEmail(email, subject, body);
        
        return true;
	}
	
	@Override
    public boolean verifyOtp(String email, String otp) {
        Optional<ClinicUser> userOpt = clinicUserRepository.findByUsername(email);
        if (userOpt.isEmpty()) return false;
        
        ClinicUser user = userOpt.get();
        Optional<PasswordResetToken> tokenOpt = passwordResetTokenRepository.findByUser(user);
        
        // Return true ONLY if token exists, matches the input, and is not expired
        return tokenOpt.isPresent() && tokenOpt.get().getOtp().equals(otp) && !tokenOpt.get().isExpired();
    }

	@Transactional
	@Override
	public boolean verifyOtpAndUpdatePassword(String email, String otp, String newPassword) {
		// TODO Auto-generated method stub
		if (!verifyOtp(email, otp)) {
			return false; // Fails if OTP is wrong, expired, or user doesn't exist
		}

		ClinicUser user = clinicUserRepository.findByUsername(email).get();
		PasswordResetToken tokenOpt = passwordResetTokenRepository.findByUser(user).get();

		user.setPassword(passwordEncoder.encode(newPassword));
		clinicUserRepository.save(user);

		// Delete the OTP so it can't be reused
		passwordResetTokenRepository.delete(tokenOpt);
		return true;
	}
}
