package com.dentalClinic.services.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dentalClinic.entities.Appointment;
import com.dentalClinic.entities.TreatmentItem;
import com.dentalClinic.repositories.AppointmentRepository;
import com.dentalClinic.repositories.TreatmentItemRepository;
import com.dentalClinic.services.TreatmentService;

@Service
public class TreatmentServiceImpl implements TreatmentService {
	
	@Autowired
	private AppointmentRepository appointmentRepository;
	
	@Autowired
	private TreatmentItemRepository treatmentItemRepository;

	@Override
	@Transactional
	public boolean processAndSaveTreatments(Long appointmentId, List<Long> treatmentIds) {
		// TODO Auto-generated method stub
		Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
		
		if(appointmentOpt.isEmpty()) {
			return false;
		}
		
		Appointment appointment = appointmentOpt.get();
		
		// 1. If doctor selected nothing, reset bill to 0
		if(treatmentIds == null || treatmentIds.isEmpty()) {
			appointment.setTotalCost(0.0);
			appointment.getPerformedTreatments().clear();
			appointmentRepository.save(appointment);
			return true;
		}
		
		// 2. Fetch the treatments
		List<TreatmentItem> selectedTreatments = treatmentItemRepository.findAllById(treatmentIds);
		
		// 3. The Business Logic: Calculate the final bill securely
		double finalBill = 0.0;
		for(TreatmentItem item : selectedTreatments) {
			finalBill += item.getCost();
		}
		
		// 4. Save to the entity
		appointment.setPerformedTreatments(selectedTreatments);
		appointment.setTotalCost(finalBill);
		appointmentRepository.save(appointment);
		
		return true;
	}

	@Override
	public List<TreatmentItem> getAllTreatments() {
		// TODO Auto-generated method stub
		return treatmentItemRepository.findAll();
	}
	
	

}
