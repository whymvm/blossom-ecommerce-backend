package com.blossom.ecommerce.infrastructure.config;

import java.time.Clock;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class ClockConfiguration {

	/**
	 * The application services use it to pass the current time to the domain. PostgreSQL saves microseconds, so the clock
	 * gives microseconds too. With nanoseconds, a new order and the same order from the database had different dates.
	 */
	@Bean
	Clock clock() {
		return Clock.tick(Clock.systemUTC(), Duration.of(1, ChronoUnit.MICROS));
	}

}
