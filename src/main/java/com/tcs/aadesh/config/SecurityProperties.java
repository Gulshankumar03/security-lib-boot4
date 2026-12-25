package com.tcs.aadesh.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@ConfigurationProperties(prefix = "aadesh.security")
@Validated
public record SecurityProperties(

        @Valid
        @NotNull(message = "aadesh.security.jwt configuration is required")
        Jwt jwt,

        @NotNull(message = "aadesh.security.permit-all must not be null")
        List<@NotBlank(message = "aadesh.security.permit-all must not contain blank entries")
        
        String> permitAll

) {

    public record Jwt(

            @NotBlank(message = "aadesh.security.jwt.public-key-path is required and must not be empty")
            String publicKeyPath

    ) {
    }
}