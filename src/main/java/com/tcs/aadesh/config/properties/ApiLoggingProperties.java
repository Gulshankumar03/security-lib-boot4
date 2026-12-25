package com.tcs.aadesh.config.properties;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "aadesh.logging")
public record ApiLoggingProperties(
		
		boolean enabled, 
		List<String> excludePaths
		
) {

	public ApiLoggingProperties {
		if (excludePaths == null || excludePaths.isEmpty()) {
			excludePaths = List.of("/actuator/**", "/error");
		}
	}
}