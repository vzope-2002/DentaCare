package com.dentalClinic.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dentalClinic.entities.DentalService;

public interface DentalServiceRepository extends JpaRepository<DentalService, Long> {

}
