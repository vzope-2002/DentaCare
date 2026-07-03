package com.dentalClinic;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.dentalClinic.entities.ClinicUser;
import com.dentalClinic.enums.Role;
import com.dentalClinic.repositories.ClinicUserRepository;

@SpringBootApplication
@EnableAsync
public class DentalClinicWebsiteApplication {

	public static void main(String[] args) {
		SpringApplication.run(DentalClinicWebsiteApplication.class, args);
	}

	@Bean
	public CommandLineRunner createInitialAdmin(ClinicUserRepository userRepository, PasswordEncoder passwordEncoder,
			@Value("${app.setup.admin.username}") String adminUsername,
			@Value("${app.setup.admin.password}") String adminPassword) {
		return args -> {
			// Check if the admin user already exists
			if (userRepository.findByUsername("admin").isEmpty()) {

				ClinicUser admin = new ClinicUser();
				admin.setUsername(adminUsername);
				// We MUST encrypt the password before saving it to the database
				admin.setPassword(passwordEncoder.encode(adminPassword));
				admin.setRole(Role.ROLE_ADMIN);

				userRepository.save(admin);
				System.out.println("Default admin user created in the database!");
			}
		};
	}

}
