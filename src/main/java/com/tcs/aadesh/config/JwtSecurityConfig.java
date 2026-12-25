package com.tcs.aadesh.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.interfaces.RSAPublicKey;
import java.util.Set;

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

import com.tcs.aadesh.filter.LoginSessionFilter;
import com.tcs.aadesh.jwt.PemKeyLoader;
import com.tcs.aadesh.session.LoginSessionRepository;

@AutoConfiguration(beforeName = { "org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration",
		"org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration" })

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

		String pem = Files.readString(Path.of(securityProperties.getJwt().getPublicKeyPath()));

		return PemKeyLoader.loadPublicKey(pem);
	}

	@Bean
	@ConditionalOnMissingBean
	public JwtDecoder jwtDecoder(RSAPublicKey publicKey) {

		return NimbusJwtDecoder.withPublicKey(publicKey).build();
	}

	@Bean
	@ConditionalOnMissingBean(SecurityFilterChain.class)
	public SecurityFilterChain jwtSecurityFilterChain(HttpSecurity http, SecurityProperties securityProperties,
			@Lazy LoginSessionRepository loginSessionRepository) throws Exception {

		http.csrf(csrf -> csrf.disable());

		http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

		http.authorizeHttpRequests(auth -> {

			for (String rule : securityProperties.getPermitAll()) {
				configurePermitAllRule(auth, rule);
			}

			auth.anyRequest().authenticated();
		});

		http.oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));

		http.addFilterAfter(new LoginSessionFilter(loginSessionRepository), BearerTokenAuthenticationFilter.class);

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
