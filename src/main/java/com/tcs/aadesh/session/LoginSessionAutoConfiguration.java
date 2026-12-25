package com.tcs.aadesh.session;


import org.springframework.boot.autoconfigure.AutoConfigurationPackage;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

@Configuration
@AutoConfigurationPackage(basePackages = "com.tcs.aadesh.session")
//@AutoConfigurationPackage(basePackageClasses = LoginSession.class)
public class LoginSessionAutoConfiguration {
	@PostConstruct
	public void test() {
		System.out.println("******** LoginSessionAutoConfiguration LOADED ********");
	}
}