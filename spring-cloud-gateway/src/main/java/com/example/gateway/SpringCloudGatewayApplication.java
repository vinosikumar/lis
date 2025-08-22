package com.example.gateway;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;

import com.example.gateway.config.ApiEndPoints;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@SpringBootApplication
@EnableDiscoveryClient
@OpenAPIDefinition(info = @Info(title = "API Gateway", version = "1.0", description = "Documentation API Gateway v1.0"))
public class SpringCloudGatewayApplication {
	public static void main(String[] args) {
		SpringApplication.run(SpringCloudGatewayApplication.class, args);
	}

	@Autowired
	ApiEndPoints apiEndPoints;
	
	@Bean
	public RouteLocator routeLocator(RouteLocatorBuilder builder) {
		return builder.routes()
				.route(r -> r.path("/acknowledge/v3/api-docs").and().method(HttpMethod.GET).uri(apiEndPoints.getAcknowledge()))
				.route(r -> r.path("/testbase/v3/api-docs").and().method(HttpMethod.GET).uri(apiEndPoints.getTestbase()))
				.route(r -> r.path("/facility/v3/api-docs").and().method(HttpMethod.GET).uri(apiEndPoints.getFacility()))
				.route(r -> r.path("/order/v3/api-docs").and().method(HttpMethod.GET).uri(apiEndPoints.getOrder()))
				.route(r -> r.path("/patient/v3/api-docs").and().method(HttpMethod.GET).uri(apiEndPoints.getPatient()))
				.route(r -> r.path("/registration/v3/api-docs").and().method(HttpMethod.GET).uri(apiEndPoints.getRegistration()))
				.route(r -> r.path("/userprofile/v3/api-docs").and().method(HttpMethod.GET).uri(apiEndPoints.getUserprofile()))
				.route(r -> r.path("/result/v3/api-docs").and().method(HttpMethod.GET).uri(apiEndPoints.getResult()))
				.build();
	}
}