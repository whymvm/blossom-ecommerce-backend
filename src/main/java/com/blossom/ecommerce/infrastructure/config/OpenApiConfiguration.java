package com.blossom.ecommerce.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class OpenApiConfiguration {

	/** The endpoints that need a token use this name in {@code @SecurityRequirement}, and Swagger shows a lock. */
	public static final String BEARER_TOKEN = "bearerToken";

	@Bean
	OpenAPI openApi(@Value("${spring.application.version}") String version) {
		SecurityScheme bearerToken = new SecurityScheme().type(SecurityScheme.Type.HTTP)
			.scheme("bearer")
			.bearerFormat("JWT")
			.description("Paste the accessToken from POST /api/v1/auth/sign-in, without the word Bearer.");
		return new OpenAPI()
			.info(new Info().title("Blossom E-commerce API")
				.description("Products, users and orders of the shop. Everyone can read the products. "
						+ "A signed-in user can create orders and see their own. "
						+ "Only an admin can add, change and delete products.")
				.version(version))
			.components(new Components().addSecuritySchemes(BEARER_TOKEN, bearerToken));
	}

}
