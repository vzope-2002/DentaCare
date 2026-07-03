package com.dentalClinic.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
	
	@Autowired
	private CustomAuthenticationSuccessHandler authenticationSuccessHandler;
	
	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) {
		String[] publicUrls = {
		        "/",
		        "/book",
		        "/services",
		        "/login",
		        "/forgot-password", 
		        "/verify-otp", 
		        "/contact/**",           
		        "/about",
		        "/inquiries/**",
		        "/error"              
		    };
	
		http.authorizeHttpRequests(auth -> auth
				.requestMatchers("/css/**", "/js/**", "/images/**").permitAll()
				.requestMatchers(publicUrls).permitAll()
				.requestMatchers("/admin/**").hasRole("ADMIN")
				.requestMatchers("/doctor/**").hasRole("DOCTOR")
				.requestMatchers("/receptionist/**").hasRole("RECEPTIONIST")
				.anyRequest().authenticated()
			)
		.formLogin(form -> form
				.loginPage("/login")
				.successHandler(authenticationSuccessHandler)
				.permitAll()
			)
		.logout(logout -> logout
				.logoutUrl("/logout")
				.logoutSuccessUrl("/?logout=true")
				.permitAll()
			);
		return http.build();
	}
	
	@Bean
	public BCryptPasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
