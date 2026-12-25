package com.tcs.aadesh.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.interfaces.RSAPublicKey;
import java.util.Set;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;

import com.tcs.aadesh.config.properties.SecurityProperties;
import com.tcs.aadesh.filter.LoginSessionFilter;
import com.tcs.aadesh.jwt.PemKeyLoader;
import com.tcs.aadesh.session.LoginSessionRepository;

@AutoConfiguration(beforeName = { 
		"org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration",
		"org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration" 
		})

@EnableConfigurationProperties(SecurityProperties.class)
public class JwtSecurityConfig {

	private static final Set<String> ALLOWED_METHODS = Set.of(
			"GET", 
			"POST", 
			"PUT", 
			"DELETE", 
			"PATCH",
			"HEAD",
			"OPTIONS", 
			"TRACE");

	@Bean
	@ConditionalOnMissingBean
	public RSAPublicKey jwtPublicKey(SecurityProperties securityProperties) throws Exception {

		String pem = Files.readString(Path.of(securityProperties.jwt().publicKeyPath()));

		return PemKeyLoader.loadPublicKey(pem);
	}

	@Bean
	@ConditionalOnMissingBean
	public JwtDecoder jwtDecoder(RSAPublicKey publicKey) {

		return NimbusJwtDecoder.withPublicKey(publicKey).build();
	}

	@Bean
	@ConditionalOnMissingBean(SecurityFilterChain.class)
	public SecurityFilterChain jwtSecurityFilterChain(
			HttpSecurity http, 
			SecurityProperties securityProperties,
			@Lazy LoginSessionRepository loginSessionRepository, 
			ObjectProvider<SecurityFilterRegistration> registrations,
			ObjectProvider<SecurityChainCustomizer> customizers) throws Exception {

		http.csrf(csrf -> csrf.disable());

		http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

		http.authorizeHttpRequests(auth -> {

			for (String rule : securityProperties.permitAll()) {
				configurePermitAllRule(auth, rule);
			}

			auth.anyRequest().authenticated();
		});

		http.oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));

		http.addFilterAfter(new LoginSessionFilter(loginSessionRepository), BearerTokenAuthenticationFilter.class);
		
		// 1. simple registrations (position enum)
		for (SecurityFilterRegistration reg : registrations.orderedStream().toList()) {
			switch (reg.position()) {
				case BEFORE_AUTHENTICATION ->
					http.addFilterBefore(reg.filter(), BearerTokenAuthenticationFilter.class);
				case BEFORE_SESSION_CHECK ->
					http.addFilterBefore(reg.filter(), LoginSessionFilter.class);
				case AFTER_SESSION_CHECK ->
					http.addFilterAfter(reg.filter(), LoginSessionFilter.class);
				default ->
					throw new IllegalStateException("Unsupported filter position: " + reg.position());
			}
		}
		
		/*
		 *In a service (For registering filters into spring security filter chain):
		 * 
		 * @Configuration public class OrderSecurityCustomization {
		 * 
		 * @Bean
		 * 
		 * @Order(1) public SecurityChainCustomizer auditFilterCustomizer(AuditService
		 * auditService) { return http -> http.addFilterAfter(new
		 * AuditFilter(auditService), LoginSessionFilter.class); } }
		 */

		// 2. advanced customizers (full HttpSecurity access)
		for (SecurityChainCustomizer customizer : customizers.orderedStream().toList()) {
			customizer.customize(http);
		}
		

		/*
		 * In a service (For registering filters into spring security filter chain):
		 * 
		 * @Bean public SecurityFilterRegistration auditFilter(AuditService
		 * auditService) { return new SecurityFilterRegistration(new
		 * AuditFilter(auditService), FilterPosition.AFTER_SESSION_CHECK); }
		 */

		return http.build();
	}

	private void configurePermitAllRule(
			AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry auth,
			String rule) {

		if (rule == null || rule.trim().isEmpty()) {
			throw new IllegalArgumentException("Security permit-all rule cannot be empty");
		}

		String[] parts = rule.split(":", 2);

		if (parts.length != 2) {
			throw new IllegalArgumentException("Invalid security rule: " + rule + ". Expected METHOD:PATH");
		}

		String method = parts[0].trim().toUpperCase();
		String path = parts[1].trim();

		if (method.isEmpty() || path.isEmpty()) {
			throw new IllegalArgumentException("Invalid security rule: " + rule + ". Expected METHOD:PATH");
		}

		if (!ALLOWED_METHODS.contains(method)) {
			throw new IllegalArgumentException("Invalid HTTP method '" + method + "' in security rule: " + rule);
		}

		auth.requestMatchers(HttpMethod.valueOf(method), path).permitAll();
	}
}
