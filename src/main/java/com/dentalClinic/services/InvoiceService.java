package com.dentalClinic.services;

import com.dentalClinic.entities.Invoice;

public interface InvoiceService {

	Invoice getPrescriptionForDownload(Long appointmentId);
}
