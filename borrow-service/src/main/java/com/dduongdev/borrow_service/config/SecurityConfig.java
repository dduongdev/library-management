package com.dduongdev.borrow_service.config;

import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
	@Value("${spring.security.oauth2.resourceserver.jwt.secret-key}")
	private String jwtSecretKey;

	@SuppressWarnings("removal")
	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.csrf(csrf -> csrf.disable())
				.authorizeHttpRequests(authorize -> authorize.requestMatchers("/api/borrows/**").authenticated()
						.requestMatchers("/actuator/**").permitAll().anyRequest().denyAll())
				.oauth2ResourceServer(oauth2 -> oauth2.jwt());

		return http.build();
	}

	@Bean
	public JwtDecoder jwtDecoder() {
		byte[] keyBytes = jwtSecretKey.getBytes();

		SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "HmacSHA256");

		return NimbusJwtDecoder.withSecretKey(secretKey).build();
	}
}