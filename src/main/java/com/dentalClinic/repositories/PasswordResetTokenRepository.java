package com.dentalClinic.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dentalClinic.entities.ClinicUser;
import com.dentalClinic.entities.PasswordResetToken;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
	
	Optional<PasswordResetToken> findByUser(ClinicUser user);
    
    Optional<PasswordResetToken> findByOtp(String otp);

    void deleteByUser(ClinicUser user);
	
}
