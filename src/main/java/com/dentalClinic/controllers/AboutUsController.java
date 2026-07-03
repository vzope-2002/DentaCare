package com.dentalClinic.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.dentalClinic.services.DoctorService;
import com.dentalClinic.services.TreatmentService;

@Controller
public class AboutUsController {

	@Autowired
	private DoctorService doctorService;
	
	@Autowired
	private TreatmentService treatmentService;
	
	@GetMapping("/about")
    public String showAboutPage(Model model) {
        model.addAttribute("doctors", doctorService.getAllDoctors());
        model.addAttribute("treatments", treatmentService.getAllTreatments());
        
        return "about";
    }
}
