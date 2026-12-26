package com.blossom.ecommerce.infrastructure.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class ClockConfiguration {

	/** The application services use it to pass the current time to the domain. */
	@Bean
	Clock clock() {
		return Clock.systemUTC();
	}

}
