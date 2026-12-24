package com.blossom.ecommerce;

import org.springframework.boot.SpringApplication;

public class TestBlossomEcommerceBackendApplication {

	public static void main(String[] args) {
		SpringApplication.from(BlossomEcommerceBackendApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
