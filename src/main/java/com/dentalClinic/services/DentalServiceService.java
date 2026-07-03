package com.dentalClinic.services;

import java.util.List;

import com.dentalClinic.entities.DentalService;

public interface DentalServiceService {

	public List<DentalService> getAllServices();
	
	public DentalService getServiceById(Long id);
	
	public void saveService(DentalService dentalService);
	
	public void deleteService(Long id);
}
