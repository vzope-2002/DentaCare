package com.dentalClinic.controllers;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.dentalClinic.entities.Appointment;
import com.dentalClinic.entities.ClinicUser;
import com.dentalClinic.entities.Doctor;
import com.dentalClinic.entities.PatientInquiry;
import com.dentalClinic.enums.Role;
import com.dentalClinic.repositories.ClinicUserRepository;
import com.dentalClinic.repositories.DoctorRepository;
import com.dentalClinic.services.AdminService;
import com.dentalClinic.services.AppointmentService;
import com.dentalClinic.services.EmailService;

@Controller
@RequestMapping(path = "/admin")
public class AdminController {

	@Autowired
	private AdminService adminService;
	
	@GetMapping("/dashboard")
	public String showAdminDashboard(
			@RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate selectedDate,
			Model model) {
		
		if (selectedDate == null) {
            selectedDate = LocalDate.now();
        }
		
		Map<String, Object> metrics = adminService.getDashboardMetrics(selectedDate);
        model.addAllAttributes(metrics);
        model.addAttribute("recentInquiries", adminService.getRecentPatientInquiries());
        
        return "admin/dashboard";
	}
	
	@GetMapping("/doctors")
	public String manageDoctors(Model model) {
		model.addAttribute("doctors", adminService.getAllDoctors());
		model.addAttribute("newDoctor", new Doctor());
		return "admin/manage-doctors";
	}
	
	@PostMapping("/doctors/add")
	public String addDoctor(@ModelAttribute Doctor doctor) {
		adminService.addDoctorAccount(doctor);
        return "redirect:/admin/doctors?doctorAdded=true";
	}

    @GetMapping("/receptionists")
    public String manageReceptionists(Model model) {
        // Fetch only users who are Receptionists
        model.addAttribute("receptionists", adminService.getAllReceptionists());
        return "admin/manage-receptionist";
    }
    
    // 2. Handle the Form Submission to create a new Receptionist
    @PostMapping("/receptionists/add")
    public String addReceptionist(@ModelAttribute ClinicUser clinicUser,
    		@RequestParam("email") String email) {
        
    	boolean isSuccess = adminService.addReceptionistAccount(clinicUser, email);
        
        if (!isSuccess) {
            return "redirect:/admin/receptionists?error=duplicate";
        }
        return "redirect:/admin/receptionists?receptionistAdded=true";
    }
    
    @GetMapping("/inquiries/reply/{id}")
	public String showReplyForm(@PathVariable("id") Long id, Model model) {
		PatientInquiry inquiry = adminService.getInquiryById(id);
		
		if (inquiry == null) {
			return "redirect:/admin/dashboard?error=not_found";
		}
		
		model.addAttribute("inquiry", inquiry);
		return "admin/reply-inquiry";
	}

	@PostMapping("/inquiries/reply/{id}")
	public String submitReply(@PathVariable("id") Long id, @RequestParam("replyMessage") String replyMessage) {
		boolean success = adminService.sendInquiryReply(id, replyMessage);
		
		if (success) {
			return "redirect:/admin/dashboard?replySuccess=true";
		}
		return "redirect:/admin/dashboard?error=send_failed";
	}
}
