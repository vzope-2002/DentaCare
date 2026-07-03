package com.dentalClinic.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.dentalClinic.entities.DentalService;
import com.dentalClinic.services.DentalServiceService;

@Controller
@RequestMapping("/admin/services")
public class AdminServiceController {

	@Autowired
	private DentalServiceService dentalServiceService;
	
	@GetMapping
	public String listServices(Model model) {
		List<DentalService> allServices = dentalServiceService.getAllServices();
		model.addAttribute("services", allServices);
		return "admin/manage-services";
	}
	
	@GetMapping("/add")
	public String showAddForm(Model model) {
		model.addAttribute("dentalService", new DentalService());
		model.addAttribute("pageTitle", "Add New Treatment");
		return "admin/service-form";
	}
	
	@GetMapping("/edit/{id}")
	public String showEditForm(@PathVariable Long id, Model model) {
		DentalService existingService = dentalServiceService.getServiceById(id);
		model.addAttribute("dentalService", existingService);
		model.addAttribute("pageTitle", "Edit Treatment Details");
		return "admin/service-form";
	}
	
	@PostMapping("/save")
	public String saveService(@ModelAttribute("dentalService") DentalService dentalService) {
		dentalServiceService.saveService(dentalService);
		return "redirect:/admin/services?serviceSaved=true";
	}
	
	@GetMapping("/delete/{id}")
	public String DeleteService(@PathVariable Long id) {
		dentalServiceService.deleteService(id);
		return "redirect:/admin/services?serviceDeleted=true";
	}
}
