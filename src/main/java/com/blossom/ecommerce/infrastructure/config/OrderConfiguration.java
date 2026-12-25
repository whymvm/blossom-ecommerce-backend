package com.blossom.ecommerce.infrastructure.config;

import com.blossom.ecommerce.application.order.CreateOrderUseCase;
import com.blossom.ecommerce.application.order.GetOrderHistoryUseCase;
import com.blossom.ecommerce.domain.repository.OrderRepository;
import com.blossom.ecommerce.domain.repository.ProductRepository;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class OrderConfiguration {

	@Bean
	CreateOrderUseCase createOrderUseCase(OrderRepository orders, ProductRepository products, Clock clock) {
		return new CreateOrderUseCase(orders, products, clock);
	}

	@Bean
	GetOrderHistoryUseCase getOrderHistoryUseCase(OrderRepository orders) {
		return new GetOrderHistoryUseCase(orders);
	}

}
