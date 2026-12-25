package com.blossom.ecommerce.infrastructure.web.dto;

import com.blossom.ecommerce.domain.model.order.Order;
import com.blossom.ecommerce.domain.model.order.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(UUID id, OrderStatus status, List<OrderItemResponse> items, BigDecimal total,
		Instant createdAt) {

	public static OrderResponse from(Order order) {
		List<OrderItemResponse> items = order.items().stream().map(OrderItemResponse::from).toList();
		return new OrderResponse(order.id(), order.status(), items, order.total(), order.createdAt());
	}

}
