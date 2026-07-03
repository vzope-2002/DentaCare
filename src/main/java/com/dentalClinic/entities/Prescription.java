package com.dentalClinic.entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "prescriptions")
public class Prescription {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@OneToOne
	@JoinColumn(name = "appointment_id", nullable = false)
	private Appointment appointment;
	
	@Column(columnDefinition = "TEXT")
	private String advice;
	
	private LocalDateTime prescribedAt = LocalDateTime.now();
	
	// Link to the specific drugs. CascadeType.ALL means if we save the Prescription, it automatically saves the Items!
	@OneToMany(mappedBy = "prescription", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<PrescriptionItems> items = new ArrayList<>();
	
	// Helper method to link items easily
    public void addItem(PrescriptionItems item) {
        items.add(item);
        item.setPrescription(this);
    }

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Appointment getAppointment() {
		return appointment;
	}

	public void setAppointment(Appointment appointment) {
		this.appointment = appointment;
	}

	public String getAdvice() {
		return advice;
	}

	public void setAdvice(String advice) {
		this.advice = advice;
	}

	public LocalDateTime getPrescribedAt() {
		return prescribedAt;
	}

	public void setPrescribedAt(LocalDateTime prescribedAt) {
		this.prescribedAt = prescribedAt;
	}

	public List<PrescriptionItems> getItems() {
		return items;
	}

	public void setItems(List<PrescriptionItems> items) {
		this.items = items;
	}
    
    
}
