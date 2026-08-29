package be.ucll.cloudnative.groep9.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;

@Validated
@ConfigurationProperties(prefix = "cosmos")
public record CosmosProperties(
        @NotBlank String uri,
        @NotBlank String key,
        @NotBlank String database) {
}