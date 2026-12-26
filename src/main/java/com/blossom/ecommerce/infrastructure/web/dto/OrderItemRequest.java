package com.blossom.ecommerce.infrastructure.web.dto;

import com.blossom.ecommerce.application.order.OrderLine;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record OrderItemRequest(@NotNull UUID productId, @Schema(example = "1") @NotNull Integer quantity) {

	OrderLine toLine() {
		return new OrderLine(productId, quantity);
	}

}
