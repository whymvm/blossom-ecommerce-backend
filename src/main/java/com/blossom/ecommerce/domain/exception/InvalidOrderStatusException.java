package com.blossom.ecommerce.domain.exception;

import com.blossom.ecommerce.domain.model.order.OrderStatus;

/** The order cannot move to the requested status. */
public final class InvalidOrderStatusException extends DomainException {

	public InvalidOrderStatusException(OrderStatus from, OrderStatus to) {
		super("An order cannot change from %s to %s".formatted(from, to));
	}

	@Override
	public String code() {
		return "INVALID_ORDER_STATUS";
	}

}
