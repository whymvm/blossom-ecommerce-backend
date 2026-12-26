package com.blossom.ecommerce.infrastructure.web.dto;

import com.blossom.ecommerce.application.order.OrderLine;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record OrderRequest(@NotNull List<@NotNull @Valid OrderItemRequest> items) {

	public List<OrderLine> toLines() {
		return items.stream().map(OrderItemRequest::toLine).toList();
	}

}
