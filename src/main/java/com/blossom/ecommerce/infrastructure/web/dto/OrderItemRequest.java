package com.blossom.ecommerce.infrastructure.web.dto;

import com.blossom.ecommerce.application.order.OrderLine;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record OrderItemRequest(@NotNull UUID productId, @NotNull Integer quantity) {

	OrderLine toLine() {
		return new OrderLine(productId, quantity);
	}

}
