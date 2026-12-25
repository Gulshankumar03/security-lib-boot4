package com.tcs.aadesh.config;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;

@FunctionalInterface
public interface SecurityChainCustomizer {

	void customize(HttpSecurity http) throws Exception;
}