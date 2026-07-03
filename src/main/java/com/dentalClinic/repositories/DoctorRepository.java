package com.dentalClinic.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dentalClinic.entities.Doctor;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

	public Doctor findByEmail(String email);
}
