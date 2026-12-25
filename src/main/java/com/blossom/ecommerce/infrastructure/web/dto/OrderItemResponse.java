package com.blossom.ecommerce.infrastructure.web.dto;

import com.blossom.ecommerce.domain.model.order.OrderItem;
import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponse(UUID productId, String productName, BigDecimal unitPrice, int quantity,
		BigDecimal subtotal) {

	static OrderItemResponse from(OrderItem item) {
		return new OrderItemResponse(item.productId(), item.productName(), item.unitPrice(), item.quantity(),
				item.subtotal());
	}

}
