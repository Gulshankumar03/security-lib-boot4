package com.tcs.aadesh.config;

import java.util.Objects;

import com.tcs.aadesh.constant.FilterPosition;

import jakarta.servlet.Filter;

public record SecurityFilterRegistration(
		Filter filter, 
		FilterPosition position
) {
	public SecurityFilterRegistration {
		Objects.requireNonNull(filter, "filter must not be null");
		Objects.requireNonNull(position, "filter position must not be null");
	}
}
