package com.dentalClinic.services.impl;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.dentalClinic.entities.Appointment;
import com.dentalClinic.entities.Invoice;
import com.dentalClinic.entities.Prescription;
import com.dentalClinic.entities.PrescriptionItems;
import com.dentalClinic.entities.TreatmentItem;
import com.dentalClinic.services.PdfService;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.LineSeparator;

@Service
public class PdfServiceImpl implements PdfService {

	@Override
	public byte[] generatePrescriptionPdf(Prescription prescription) {
		// TODO Auto-generated method stub
		ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, out);
        document.open();
        
        try {
        	LineSeparator solidLine = new LineSeparator(1, 100, java.awt.Color.LIGHT_GRAY, Element.ALIGN_CENTER, -2);
        	
            // --- HEADER INFO ---
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, Font.BOLD);
            Paragraph clinicName = new Paragraph("DENTACARE CLINIC", titleFont);
            clinicName.setAlignment(Element.ALIGN_CENTER);
            document.add(clinicName);
        
            Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 12, Font.NORMAL);
            Paragraph tagline = new Paragraph("Advanced Dental & Implant Center", subFont);
            tagline.setAlignment(Element.ALIGN_CENTER);
            document.add(tagline);
            
            document.add(new Paragraph(" "));
            document.add(new Chunk(solidLine));
            document.add(new Paragraph(" "));
            
            // --- PATIENT DETAILS ---
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            String patientName = prescription.getAppointment().getPatientName();
            
            Integer age = prescription.getAppointment().getAge();
			String ageText = (age != null) ? " (" + age + " Yrs)" : "";
            
            String date = prescription.getPrescribedAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
            
            String docName = "Doctor";
            if (prescription.getAppointment().getDoctor() != null) {
                docName = prescription.getAppointment().getDoctor().getName();
            }
            
            document.add(new Paragraph("Patient Name: " + patientName + ageText, boldFont));
            document.add(new Paragraph("Date: " + date, subFont));
            document.add(new Paragraph("Consulting Doctor: " + docName, boldFont));
            
            document.add(new Paragraph(" "));
            Font rxFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24);
            document.add(new Paragraph("Rx", rxFont));
            document.add(new Paragraph(" "));
            
            // --- THE MEDICINE TABLE ---
            if (prescription.getItems() != null && !prescription.getItems().isEmpty()) {
                PdfPTable table = new PdfPTable(4); 
                table.setWidthPercentage(100);
                table.setSpacingBefore(10f);
                table.setSpacingAfter(10f);
                
                String[] headers = {"Medicine Name", "Dosage", "Frequency", "Duration"};
                for (String header : headers) {
                    PdfPCell cell = new PdfPCell(new Phrase(header, boldFont));
                    cell.setPadding(5);
                    cell.setBackgroundColor(new java.awt.Color(240, 240, 240)); 
                    table.addCell(cell);
                }
                
                for (PrescriptionItems item : prescription.getItems()) {
                    table.addCell(new Phrase(item.getMedicineName(), subFont));
                    table.addCell(new Phrase(item.getDosage() != null ? item.getDosage() : "", subFont));
                    table.addCell(new Phrase(item.getFrequency() != null ? item.getFrequency() : "", subFont));
                    table.addCell(new Phrase(item.getDuration() != null ? item.getDuration() : "", subFont));
                }
                document.add(table);
            }
            
            // --- CLINICAL ADVICE ---
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Advice / Instructions:", boldFont));
            document.add(new Paragraph(prescription.getAdvice() != null ? prescription.getAdvice() : "None", subFont));
            
            document.add(new Paragraph(" "));
            document.add(new Chunk(solidLine));
            Paragraph footer = new Paragraph("This is a digitally generated prescription and does not require a physical signature.", FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10));
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);
            
        } catch (Exception e) {
            e.printStackTrace();
          } finally {
            document.close();
        }
        
        return out.toByteArray();
	}

	@Override
	public byte[] generateInvoicePdf(Invoice invoice) {
		// TODO Auto-generated method stub
		Appointment appointment = invoice.getAppointment();
		
		ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, out);
        document.open();
        
        try {
            // --- HEADER ---
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22);
            Paragraph clinicName = new Paragraph("DENTACARE CLINIC - PAYMENT INVOICE", titleFont);
            clinicName.setAlignment(Element.ALIGN_CENTER);
            document.add(clinicName);
            
            document.add(new Paragraph(" "));
            document.add(new Chunk(new LineSeparator(1, 100, Color.LIGHT_GRAY, Element.ALIGN_CENTER, -2)));
            document.add(new Paragraph(" "));

            // --- INVOICE DETAILS ---
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12);
            
            Integer age = appointment.getAge();
			String ageText = (age != null) ? " (" + age + " Yrs)" : "";
            
            document.add(new Paragraph("Invoice No: INV-" + invoice.getId() + "000", boldFont));
            document.add(new Paragraph("Patient Name: " + appointment.getPatientName() + ageText, normalFont));
            document.add(new Paragraph("Date: " + invoice.getPaymentDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")), normalFont));
            document.add(new Paragraph("Payment Mode: " + invoice.getPaymentMode() + ("UPI".equals(invoice.getPaymentMode()) ? " (UTR: " + invoice.getUtrNumber() + ")" : ""), normalFont));
            
            document.add(new Paragraph(" "));

            // --- BILLING TABLE ---
            PdfPTable table = new PdfPTable(2); 
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3f, 1f});

            PdfPCell cell1 = new PdfPCell(new Phrase("Description", boldFont));
            PdfPCell cell2 = new PdfPCell(new Phrase("Amount (INR)", boldFont));
            cell1.setBackgroundColor(new Color(240, 240, 240));
            cell2.setBackgroundColor(new Color(240, 240, 240));
            cell2.setHorizontalAlignment(Element.ALIGN_RIGHT);
            table.addCell(cell1);
            table.addCell(cell2);

            // Row 1: The Booking Fee
            table.addCell(new Phrase("Base Consultation / Booking Fee", normalFont));
            PdfPCell feeCell = new PdfPCell(new Phrase("₹500.0", normalFont));
            feeCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            table.addCell(feeCell);

            // Rows: Dynamic Treatments from the Doctor
            if (appointment.getPerformedTreatments() != null) {
                for (TreatmentItem t : appointment.getPerformedTreatments()) {
                    table.addCell(new Phrase(t.getName(), normalFont));
                    PdfPCell costCell = new PdfPCell(new Phrase("₹" + t.getCost(), normalFont));
                    costCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
                    table.addCell(costCell);
                }
            }

            // Total Row (Using the total amount from your Invoice entity!)
            PdfPCell totalTextCell = new PdfPCell(new Phrase("AMOUNT PAID", boldFont));
            totalTextCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            
            PdfPCell totalValCell = new PdfPCell(new Phrase("₹" + invoice.getAmount(), boldFont));
            totalValCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalValCell.setBackgroundColor(new Color(220, 255, 220)); // Light Green to show PAID
            
            table.addCell(totalTextCell);
            table.addCell(totalValCell);

            document.add(table);
            
            // --- FOOTER ---
            document.add(new Paragraph(" "));
            Paragraph footer = new Paragraph("Thank you for choosing DentaCare. This is a computer-generated invoice.", FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10));
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            document.close();
        }
        return out.toByteArray();
	}

}
