package com.dentalClinic.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.dentalClinic.entities.ClinicUser;
import com.dentalClinic.repositories.ClinicUserRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

	@Autowired
	private ClinicUserRepository clinicUserRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		ClinicUser clinicUser = clinicUserRepository.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
		
		return User.builder()
				.username(clinicUser.getUsername())
				.password(clinicUser.getPassword())
				.authorities(clinicUser.getRole().name())
				.build();
	}

}
