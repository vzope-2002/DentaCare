package com.dentalClinic.services;

import com.dentalClinic.entities.Prescription;

public interface PdfService {

	byte[] generatePrescriptionPdf(Prescription prescription);
	
	public byte[] generateInvoicePdf(com.dentalClinic.entities.Invoice invoice);
}
