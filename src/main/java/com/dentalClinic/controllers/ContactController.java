package com.dentalClinic.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.dentalClinic.dto.ContactFormDTO;
import com.dentalClinic.services.ContactService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@Controller
public class ContactController {

	@Autowired
	private ContactService contactService;
	
	@GetMapping("/contact")
	public String showContactPage(Model model, HttpServletRequest request) {
		model.addAttribute("contactForm", new ContactFormDTO());
		
		CsrfToken csrfToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (csrfToken != null) {
            csrfToken.getToken(); // This forces the session to be created immediately
        }
		
		return "contact";
	}
	
	@PostMapping("/contact/submit")
    public String submitContactForm(@Valid @ModelAttribute ContactFormDTO form,
    		BindingResult bindingResult) {
        
		if (bindingResult.hasErrors()) {
            return "contact"; 
        }
		
        boolean isPatientVerified = contactService.processAndSendContactForm(
        		form.getName(),
        		form.getEmail(),
        		form.getSubject(),
        		form.getMessage()
        	);
        
        if (!isPatientVerified) {
            return "redirect:/contact?error=not_patient";
        }
        
        return "redirect:/contact?contactSuccess=true";
    }
	
}
