package com.dduongdev.api_gateway.config;

import java.time.Duration;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

@Configuration
public class GatewayConfig {

	@Bean
	public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
		return builder.routes().route("user-service-route", r -> r.path("/api/users/**")
				// --- Thêm bộ lọc Retry ---
				.filters(f -> f.retry(config -> {
					config.setRetries(2); // Thử lại 2 lần (tổng cộng 3 lần gọi)
					// Kích hoạt retry khi nhận được các status code này
					config.setStatuses(HttpStatus.INTERNAL_SERVER_ERROR, HttpStatus.SERVICE_UNAVAILABLE,
							HttpStatus.GATEWAY_TIMEOUT);
					// Chỉ thử lại cho các phương thức an toàn
					config.setMethods(HttpMethod.GET);
					// Cấu hình thời gian chờ giữa các lần thử lại
					config.setBackoff(Duration.ofMillis(100), Duration.ofMillis(500), 2, true);
				})).uri("lb://user-service"))

				.route("auth-service-route", r -> r.path("/api/auth/**") // Thường không cần retry cho auth
						.uri("lb://auth-service"))

				.route("book-service-route", r -> r.path("/api/books/**").filters(f -> f.retry(config -> {
					config.setRetries(2);
					config.setStatuses(HttpStatus.INTERNAL_SERVER_ERROR, HttpStatus.SERVICE_UNAVAILABLE,
							HttpStatus.GATEWAY_TIMEOUT);
					config.setMethods(HttpMethod.GET);
					config.setBackoff(Duration.ofMillis(100), Duration.ofMillis(500), 2, true);
				})).uri("lb://book-service"))

				.route("borrow-service-route", r -> r.path("/api/borrows/**").filters(f -> f.retry(config -> {
					config.setRetries(2);
					config.setStatuses(HttpStatus.INTERNAL_SERVER_ERROR, HttpStatus.SERVICE_UNAVAILABLE,
							HttpStatus.GATEWAY_TIMEOUT);
					config.setMethods(HttpMethod.GET);
					config.setBackoff(Duration.ofMillis(100), Duration.ofMillis(500), 2, true);
				})).uri("lb://borrow-service")).build();
	}
}