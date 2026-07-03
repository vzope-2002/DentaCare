package com.dentalClinic.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dentalClinic.entities.ClinicUser;
import com.dentalClinic.enums.Role;

public interface ClinicUserRepository extends JpaRepository<ClinicUser, Long> {

	Optional<ClinicUser> findByUsername(String username);
	
	List<ClinicUser> findByRole(Role roleReceptionist);
}
