package com.dentalClinic.config;

import java.io.IOException;
import java.util.Collection;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.dentalClinic.enums.Role;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException, ServletException {

		String redirectUrl = "/";
		
		Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
		
		System.out.println("=== LOGIN SUCCESS ===");
        System.out.println("User Authorities found: " + authorities);
        
		for(GrantedAuthority authority : authorities) {
			String loggedInUserRole = authority.getAuthority();
			
			System.out.println("Checking Role: " + loggedInUserRole);
			
			if(loggedInUserRole.equals(Role.ROLE_ADMIN.name())) {
				redirectUrl = "/admin/dashboard";
				break;
			}else if (loggedInUserRole.equals(Role.ROLE_DOCTOR.name())) {
				redirectUrl = "/doctor/dashboard";
				break;
			}else if (loggedInUserRole.equals(Role.ROLE_RECEPTIONIST.name())) {
				redirectUrl = "/receptionist/dashboard";
				break;
			}
		}
		System.out.println("Traffic Cop Redirecting to: " + redirectUrl);
		response.sendRedirect(redirectUrl);
	}

}
