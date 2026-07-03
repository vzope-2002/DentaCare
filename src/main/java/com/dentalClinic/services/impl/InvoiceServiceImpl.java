package com.dentalClinic.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dentalClinic.entities.Invoice;
import com.dentalClinic.repositories.InvoiceRepository;
import com.dentalClinic.services.InvoiceService;

@Service
public class InvoiceServiceImpl implements InvoiceService {

	@Autowired
	private InvoiceRepository invoiceRepository;
	
	@Override
	public Invoice getPrescriptionForDownload(Long appointmentId) {
		// TODO Auto-generated method stub
		return invoiceRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new RuntimeException("Invoice not found for this appointment"));
	}

}
