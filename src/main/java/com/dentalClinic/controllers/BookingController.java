package com.dentalClinic.controllers;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.dentalClinic.entities.Appointment;
import com.dentalClinic.entities.DentalService;
import com.dentalClinic.services.AppointmentService;
import com.dentalClinic.services.DentalServiceService;

import jakarta.validation.Valid;

@Controller
public class BookingController {

	@Autowired
	private DentalServiceService dentalServiceService;
	
	@Autowired
	private AppointmentService appointmentService;
	
	@GetMapping("/book")
	public String showBookingForm(@RequestParam(required = false) Long serviceId, Model model) {
		// Send a blank appointment object to the form
		model.addAttribute("appointment", new Appointment());
		
		// Send the list of all services to populate the dropdown menu
		List<DentalService> allServices = dentalServiceService.getAllServices();
		model.addAttribute("services", allServices);
		
		// If the user clicked "Book This" from a specific service, pre-select it
		if(serviceId != null) {
			model.addAttribute("selectedServiceId", serviceId);
		}
		
		LocalDate today = LocalDate.now();
		model.addAttribute("minDate", today);
		model.addAttribute("maxDate", today.plusMonths(1));
		return "book";
	}
	
	@PostMapping("/book")
	public String submitBooking(@Valid @ModelAttribute Appointment appointment, BindingResult bindingResult,
			@RequestParam Long serviceId, Model model) {
		
		if(bindingResult.hasErrors()) {
			model.addAttribute("services", dentalServiceService.getAllServices());
			model.addAttribute("minDate", LocalDate.now());
			model.addAttribute("maxDate",LocalDate.now().plusMonths(1));
			model.addAttribute("selectedServiceId", serviceId);
			
			return "book";
		}
		
		boolean isBookingSaved = appointmentService.scheduleAppointment(appointment, serviceId);
		
		if(!isBookingSaved) {
			return "redirect:/book?error=true";
		}
		// Redirect back to the home page with a success flag
		return "redirect:/?bookingSuccess=true";
	}
}
