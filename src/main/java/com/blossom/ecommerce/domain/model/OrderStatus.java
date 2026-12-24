package com.blossom.ecommerce.domain.model;

public enum OrderStatus {

	PENDING, PAID, CANCELLED;

	public boolean canChangeTo(OrderStatus next) {
		return switch (this) {
			case PENDING -> next == PAID || next == CANCELLED;
			case PAID, CANCELLED -> false;
		};
	}

}
