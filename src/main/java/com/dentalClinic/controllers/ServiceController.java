package com.dentalClinic.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.dentalClinic.entities.DentalService;
import com.dentalClinic.services.DentalServiceService;

@Controller
public class ServiceController {

	@Autowired
	private DentalServiceService dentalServiceService;

	@GetMapping("/services")
	public String showServices(Model model) {
		List<DentalService> allServices = dentalServiceService.getAllServices();
		model.addAttribute("services", allServices);

		return "services";

	}

}
