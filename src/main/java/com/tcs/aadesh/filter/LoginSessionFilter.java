package com.tcs.aadesh.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

import com.tcs.aadesh.session.LoginSessionRepository;

import java.io.IOException;

public class LoginSessionFilter extends OncePerRequestFilter {

	private static final String ACTIVE_FLAG = "Y";

	private final LoginSessionRepository loginSessionRepository;

	public LoginSessionFilter(LoginSessionRepository loginSessionRepository) {

		this.loginSessionRepository = loginSessionRepository;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		/*
		 * If there is no JWT authentication, let Spring Security continue processing.
		 */
		if (!(authentication instanceof JwtAuthenticationToken)) {

			filterChain.doFilter(request, response);
			return;
		}

		JwtAuthenticationToken jwtAuthentication = (JwtAuthenticationToken) authentication;

		String loginId = jwtAuthentication.getToken().getClaimAsString("loginId");

		String userId = jwtAuthentication.getToken().getSubject();

		/*
		 * Required JWT claims must exist.
		 */
		if (loginId == null || loginId.trim().isEmpty() || userId == null || userId.trim().isEmpty()) {

			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Required JWT claims are missing");

			return;
		}

		/*
		 * Check whether the login session is active.
		 */
		boolean active = loginSessionRepository.existsByLoginIdAndUserIdAndLoginFlag(loginId, userId, ACTIVE_FLAG);

		if (!active) {

			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Login session is inactive");

			return;
		}

		filterChain.doFilter(request, response);
	}
}
