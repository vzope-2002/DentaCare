package com.dentalClinic.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.dentalClinic.services.PasswordResetService;

@Controller
public class PasswordController {

	@Autowired
	private PasswordResetService passwordResetService;
	
	@GetMapping("/forgot-password")
    public String showForgotPasswordForm() {
        return "auth/forgot-password";
    }
	
	@PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam("email") String email, RedirectAttributes redirectAttributes) {
        boolean exists = passwordResetService.generateAndSendOtp(email);
        
        if(exists) {
            // Pass the email to the next screen so they don't have to type it again
            redirectAttributes.addAttribute("email", email);
            return "redirect:/verify-otp";
        }
        return "redirect:/forgot-password?error=notfound";
    }
	
	@GetMapping("/verify-otp")
    public String showOtpVerificationForm(@RequestParam("email") String email, Model model) {
        model.addAttribute("email", email);
        return "auth/verify-otp";
    }
	
	@PostMapping("/verify-otp")
	public String processOtpCheck(@RequestParam("email") String email,
			@RequestParam("otp") String otp,
			Model model) {
		
		boolean isValid = passwordResetService.verifyOtp(email, otp);
		
		if(isValid) {
			model.addAttribute("otpVerified", true);
			model.addAttribute("email", email);
			model.addAttribute("otp", otp);
			
			return "auth/verify-otp";
		}
		model.addAttribute("error", "Invalid or Expired OTP. Please try again.");
        model.addAttribute("email", email);
        return "auth/verify-otp";
	}
	
	@PostMapping("/update-password")
    public String processPasswordUpdate(
            @RequestParam("email") String email, 
            @RequestParam("otp") String otp,
            @RequestParam("newPassword") String newPassword,
            RedirectAttributes redirectAttributes) {
        
        boolean success = passwordResetService.verifyOtpAndUpdatePassword(email, otp, newPassword);
        
        if (success) {
            return "redirect:/login?resetSuccess=true";
        }
        // If they type the wrong OTP, send them back to try again
        return "redirect:/verify-otp?email=" + email + "&error=invalid";
    }
}
