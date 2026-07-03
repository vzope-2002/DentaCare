package com.dentalClinic.services;

import java.util.List;

import com.dentalClinic.entities.TreatmentItem;

public interface TreatmentService {

	public boolean processAndSaveTreatments(Long appointmentId, List<Long> treatmentIds);
	
	List<TreatmentItem> getAllTreatments();
}
