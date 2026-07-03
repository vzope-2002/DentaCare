package com.dentalClinic.entities;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import com.dentalClinic.enums.AppointmentStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name = "appointments")
public class Appointment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@NotBlank(message = "Patient name is required")
	private String patientName;
	
	@NotNull(message = "Age is required")
	@Min(value = 1, message = "Age must be at least 1 year")
	@Max(value = 120, message = "Please enter a valid age")
	@Column(nullable = false)
	private Integer age;
	
	@NotBlank(message = "Email is required")
	@Email(regexp = "[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,3}",
		    flags = Pattern.Flag.CASE_INSENSITIVE,
		    message = "Please provide a valid email address with a domain (e.g., .com, .in)")
	private String patientEmail;
	
	@NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[6-9][0-9]{9}$", message = "Please enter a valid 10-digit mobile number")
	private String patientPhone;
	
	@NotNull(message = "Appointment date not to be blank")
	private LocalDate appointmentDate;
	
	@NotNull(message = "Appointment time not to be blank")
	private LocalTime appointmentTime;
	
	@ManyToOne
	@JoinColumn(name = "service_id", nullable = false)
	private DentalService dentalService;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "doctor_id")
	private Doctor doctor;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private AppointmentStatus status = AppointmentStatus.SCHEDULED;
	
	@ManyToMany
	@JoinTable(
			name = "appointment_treatments",
			joinColumns = @JoinColumn(name = "appointment_id"),
			inverseJoinColumns = @JoinColumn(name = "treatment_id")
		)
	private List<TreatmentItem> performedTreatments = new ArrayList<>();
	
	private double totalCost = 0.0;
	
	public Appointment() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getPatientName() {
		return patientName;
	}

	public void setPatientName(String patientName) {
		this.patientName = patientName;
	}

	public Integer getAge() {
		return age;
	}

	public void setAge(Integer age) {
		this.age = age;
	}

	public String getPatientEmail() {
		return patientEmail;
	}

	public void setPatientEmail(String patientEmail) {
		this.patientEmail = patientEmail;
	}

	public String getPatientPhone() {
		return patientPhone;
	}

	public void setPatientPhone(String patientPhone) {
		this.patientPhone = patientPhone;
	}

	public LocalDate getAppointmentDate() {
		return appointmentDate;
	}

	public void setAppointmentDate(LocalDate appointmentDate) {
		this.appointmentDate = appointmentDate;
	}

	public LocalTime getAppointmentTime() {
		return appointmentTime;
	}

	public void setAppointmentTime(LocalTime appointmentTime) {
		this.appointmentTime = appointmentTime;
	}

	public DentalService getDentalService() {
		return dentalService;
	}

	public void setDentalService(DentalService dentalService) {
		this.dentalService = dentalService;
	}

	public Doctor getDoctor() {
		return doctor;
	}

	public void setDoctor(Doctor doctor) {
		this.doctor = doctor;
	}

	public AppointmentStatus getStatus() {
		return status;
	}

	public void setStatus(AppointmentStatus status) {
		this.status = status;
	}

	public List<TreatmentItem> getPerformedTreatments() {
		return performedTreatments;
	}

	public void setPerformedTreatments(List<TreatmentItem> performedTreatments) {
		this.performedTreatments = performedTreatments;
	}

	public double getTotalCost() {
		return totalCost;
	}

	public void setTotalCost(double totalCost) {
		this.totalCost = totalCost;
	}
	
	// --- HELPER METHOD FOR RECEPTIONIST BILLING ---
		public double getGrandTotal() {
			double total = 500.0; // base booking charge
			
			if (this.performedTreatments != null) {
				for (TreatmentItem item : this.performedTreatments) {
					total += item.getCost(); // Add the cost of each doctor's treatment
				}
			}
			
			return total;
		}
	
    
    
}
