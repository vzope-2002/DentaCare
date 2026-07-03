package com.dentalClinic.services.impl;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.dentalClinic.entities.Appointment;
import com.dentalClinic.entities.ClinicUser;
import com.dentalClinic.entities.Doctor;
import com.dentalClinic.entities.PatientInquiry;
import com.dentalClinic.enums.AppointmentStatus;
import com.dentalClinic.enums.Role;
import com.dentalClinic.repositories.AppointmentRepository;
import com.dentalClinic.repositories.ClinicUserRepository;
import com.dentalClinic.repositories.DoctorRepository;
import com.dentalClinic.repositories.PatientInquiryRepository;
import com.dentalClinic.services.AdminService;
import com.dentalClinic.services.EmailService;

@Service
public class AdminSeviceImpl implements AdminService {

	@Autowired
	private AppointmentRepository appointmentRepository;
	
	@Autowired
	private DoctorRepository doctorRepository;
	
	@Autowired
	private ClinicUserRepository clinicUserRepository;
	
	@Autowired
	private PatientInquiryRepository patientInquiryRepository;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	private EmailService emailService;
	
	/*
	 * @Override public Map<String, Object> getDashboardMetrics(LocalDate
	 * selectedDate) { // TODO Auto-generated method stub Map<String, Object>
	 * metrics = new HashMap<>(); List<Appointment> allAppointments =
	 * appointmentRepository.findAll();
	 * 
	 * long todayCount = allAppointments.stream() .filter(a ->
	 * a.getAppointmentDate().equals(LocalDate.now())) .count();
	 * 
	 * Map<String, Long> servicePopularity = allAppointments.stream()
	 * .collect(Collectors.groupingBy( a -> a.getDentalService().getServiceName(),
	 * Collectors.counting() ));
	 * 
	 * // ACTUAL REVENUE: Money in the bank (Status = COMPLETED) // Uses the exact
	 * 'totalCost' finalized by the receptionist at checkout double actualRevenue =
	 * allAppointments.stream() .filter(a -> a.getStatus() ==
	 * AppointmentStatus.COMPLETED) .mapToDouble(a -> a.getTotalCost()) .sum();
	 * 
	 * // PROJECTED REVENUE: Expected money from upcoming visits (Status = SCHEDULED
	 * or CHECKED_IN) // Uses the base price of the service they selected online as
	 * a baseline expectation double projectedRevenue = allAppointments.stream()
	 * .filter(a -> a.getStatus() == AppointmentStatus.SCHEDULED || a.getStatus() ==
	 * AppointmentStatus.CHECKED_IN) .mapToDouble(a ->
	 * a.getDentalService().getPrice()) .sum();
	 * 
	 * // REVENUE TRENDS (For charts): Only chart the ACTUAL money collected
	 * TreeMap<String, Double> actualRevenueByDate = allAppointments.stream()
	 * .filter(a -> a.getStatus() == AppointmentStatus.COMPLETED)
	 * .collect(Collectors.groupingBy( a -> a.getAppointmentDate().toString(),
	 * TreeMap::new, Collectors.summingDouble(a -> a.getTotalCost()) ));
	 * 
	 * List<Appointment> dailyAppointments =
	 * appointmentRepository.findByAppointmentDateOrderByAppointmentTimeAsc(
	 * selectedDate);
	 * 
	 * metrics.put("appointments", dailyAppointments); // Only the filtered ones!
	 * metrics.put("totalBookings", allAppointments.size());
	 * metrics.put("todayBookings", todayCount); metrics.put("servicePopularity",
	 * servicePopularity);
	 * 
	 * metrics.put("revenueByDate", actualRevenueByDate);
	 * metrics.put("actualRevenue", actualRevenue); metrics.put("projectedRevenue",
	 * projectedRevenue);
	 * 
	 * metrics.put("selectedDate", selectedDate);
	 * 
	 * return metrics; }
	 */

	@Override
	public Map<String, Object> getDashboardMetrics(LocalDate selectedDate) {

	    Map<String, Object> metrics = new HashMap<>();

	    List<Appointment> allAppointments = appointmentRepository.findAll();

	    long todayCount = allAppointments.stream()
	            .filter(a -> a.getAppointmentDate().equals(LocalDate.now()))
	            .count();

	    Map<String, Long> servicePopularity = allAppointments.stream()
	            .collect(Collectors.groupingBy(
	                    a -> a.getDentalService().getServiceName(),
	                    Collectors.counting()
	            ));

	    // ACTUAL REVENUE
	    double actualRevenue = allAppointments.stream()
	            .filter(a -> a.getStatus() == AppointmentStatus.COMPLETED)
	            .mapToDouble(a -> a.getTotalCost())
	            .sum();

	    // PROJECTED REVENUE
	    double projectedRevenue = allAppointments.stream()
	            .filter(a ->
	                    a.getStatus() == AppointmentStatus.SCHEDULED
	                    ||
	                    a.getStatus() == AppointmentStatus.CHECKED_IN
	            )
	            .mapToDouble(a -> a.getDentalService().getPrice())
	            .sum();

	    // ==========================================
	    // DATE RANGE FOR CHART
	    // 2 DAYS BEFORE TODAY TO 2 DAYS AFTER TODAY
	    // ==========================================
	    LocalDate today = LocalDate.now();

	    LocalDate startDate = today.minusDays(2);

	    LocalDate endDate = today.plusDays(2);

	    // REVENUE TRENDS (ONLY FOR SELECTED DATE RANGE)
	    TreeMap<String, Double> actualRevenueByDate = allAppointments.stream()

	            .filter(a ->
	                    a.getStatus() == AppointmentStatus.COMPLETED
	            )

	            .filter(a ->
	                    !a.getAppointmentDate().isBefore(startDate)
	                    &&
	                    !a.getAppointmentDate().isAfter(endDate)
	            )

	            .collect(Collectors.groupingBy(

	                    a -> a.getAppointmentDate().toString(),

	                    TreeMap::new,

	                    Collectors.summingDouble(
	                            a -> a.getTotalCost()
	                    )
	            ));

	    List<Appointment> dailyAppointments =
	            appointmentRepository
	                    .findByAppointmentDateOrderByAppointmentTimeAsc(selectedDate);

	    metrics.put("appointments", dailyAppointments);

	    metrics.put("totalBookings", allAppointments.size());

	    metrics.put("todayBookings", todayCount);

	    metrics.put("servicePopularity", servicePopularity);

	    metrics.put("revenueByDate", actualRevenueByDate);

	    metrics.put("actualRevenue", actualRevenue);

	    metrics.put("projectedRevenue", projectedRevenue);

	    metrics.put("selectedDate", selectedDate);

	    return metrics;
	}
	
	@Override
	public List<Doctor> getAllDoctors() {
		// TODO Auto-generated method stub
		return doctorRepository.findAll();
	}

	@Override
	public void addDoctorAccount(Doctor doctor) {
		// TODO Auto-generated method stub
		String name = doctor.getName().trim();
		String lowerCaseName = name.toLowerCase();
		
		if(!lowerCaseName.startsWith("dr.") && !lowerCaseName.startsWith("dr")) {
            doctor.setName("Dr. " + name);
        } else {
            doctor.setName(name);
        }
		
		ClinicUser doctorAccount = new ClinicUser();
		doctorAccount.setUsername(doctor.getEmail());
		doctorAccount.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
		doctorAccount.setRole(Role.ROLE_DOCTOR);
		
		clinicUserRepository.save(doctorAccount);
		doctorRepository.save(doctor);
		
		String subject = "Welcome to DentaCare - Your Staff Login Credentials";
        String body = "Hello " + doctor.getName() + ",\n\n"
                    + "Your medical staff account has been successfully created by the clinic administrator.\n\n"
                    + "You can access the Doctor Portal using the details below:\n"
                    + "Portal URL: http://localhost:8080/login\n"
                    + "Username: " + doctor.getEmail() + "\n\n"
                    + "Please set your password using the following link: \n"
                    + "https://localhost:8080/setup-password?email="+ doctor.getEmail() + "\n\n"
                    + "For security purposes, please ensure you keep these credentials safe.\n\n"
                    + "Best regards,\nDentaCare Administration";
                    
        emailService.sendSimpleEmail(doctor.getEmail(), subject, body);
	}

	@Override
	public List<ClinicUser> getAllReceptionists() {
		// TODO Auto-generated method stub
		return clinicUserRepository.findByRole(Role.ROLE_RECEPTIONIST);
	}

	@Override
	public boolean addReceptionistAccount(ClinicUser clinicUser ,String email) {
		// TODO Auto-generated method stub
		if (clinicUserRepository.findByUsername(email).isPresent()) {
            return false;
        }
		ClinicUser receptionist = new ClinicUser();
        receptionist.setUsername(email); 
        receptionist.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
        receptionist.setRole(Role.ROLE_RECEPTIONIST); 
        
        clinicUserRepository.save(receptionist);
        
        String subject = "Welcome to DentaCare - Your Staff Login Credentials";
        String body = "Hello " + clinicUser.getUsername() + ",\n\n"
                    + "Your medical staff account has been successfully created by the clinic administrator.\n\n"
                    + "You can access the Doctor Portal using the details below:\n"
                    + "Portal URL: http://localhost:8080/login\n"
                    + "Username: " + email + "\n"
                    + "Please set your password using the following link: \n"
                    + "https://localhost:8080/setup-password?email=" + clinicUser.getUsername() + "\n\n"
                    + "For security purposes, please ensure you keep these credentials safe.\n\n"
                    + "Best regards,\nDentaCare Administration";
                    
        emailService.sendSimpleEmail(email, subject, body);
        
        return true;
	}

	@Override
	public List<PatientInquiry> getRecentPatientInquiries() {
		// TODO Auto-generated method stub
		return patientInquiryRepository.findTop10ByOrderBySubmittedAtDesc();
	}

	@Override
	public PatientInquiry getInquiryById(Long id) {
		// TODO Auto-generated method stub
		return patientInquiryRepository.findById(id).orElse(null);
	}

	@Override
	public boolean sendInquiryReply(Long inquiryId, String replyMessage) {
		// TODO Auto-generated method stub
		PatientInquiry inquiry = patientInquiryRepository.findById(inquiryId).orElse(null);
        if (inquiry == null) return false;

        String subject = "Re: " + inquiry.getSubject();
        String body = "Dear " + inquiry.getName() + ",\n\n" 
                    + replyMessage + "\n\n"
                    + "Best regards,\nDentaCare Clinic Administration\n\n"
                    + "--- Original Message ---\n" + inquiry.getMessage();

        emailService.sendSimpleEmail(inquiry.getEmail(), subject, body);
        
        // delete the inquiry from the DB to clear the inbox
        patientInquiryRepository.delete(inquiry);

        return true;
	}

}
