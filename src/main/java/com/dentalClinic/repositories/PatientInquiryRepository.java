package com.dentalClinic.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dentalClinic.entities.PatientInquiry;

public interface PatientInquiryRepository extends JpaRepository<PatientInquiry, Long> {

	List<PatientInquiry> findTop10ByOrderBySubmittedAtDesc();
}
