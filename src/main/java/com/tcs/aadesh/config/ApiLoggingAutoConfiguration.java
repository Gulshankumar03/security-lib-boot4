package com.tcs.aadesh.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.tcs.aadesh.config.properties.ApiLoggingProperties;
import com.tcs.aadesh.interceptor.ApiLoggingInterceptor;

@AutoConfiguration
@ConditionalOnClass(WebMvcConfigurer.class)
@ConditionalOnProperty(prefix = "aadesh.logging", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(ApiLoggingProperties.class)
public class ApiLoggingAutoConfiguration implements WebMvcConfigurer {

	private final ApiLoggingProperties properties;

	public ApiLoggingAutoConfiguration(ApiLoggingProperties properties) {
		this.properties = properties;
	}

	@Override
	public void addInterceptors(InterceptorRegistry registry) {

		registry.addInterceptor(new ApiLoggingInterceptor())
				.addPathPatterns("/**")
				.excludePathPatterns(properties.excludePaths());
	}
}