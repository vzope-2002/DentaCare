package com.dentalClinic.services.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dentalClinic.entities.DentalService;
import com.dentalClinic.repositories.DentalServiceRepository;
import com.dentalClinic.services.DentalServiceService;

@Service
public class DentalServiceServiceImpl implements DentalServiceService {

	@Autowired
	private DentalServiceRepository dentalServiceRepository;
	
	@Override
	public List<DentalService> getAllServices() {
		
		return dentalServiceRepository.findAll();
	}

	@Override
	public DentalService getServiceById(Long id) {
		return dentalServiceRepository.findById(id).orElse(null);
	}

	@Override
	public void saveService(DentalService dentalService) {
		dentalServiceRepository.save(dentalService);
	}

	@Override
	public void deleteService(Long id) {
		dentalServiceRepository.deleteById(id);
		
	}

}
