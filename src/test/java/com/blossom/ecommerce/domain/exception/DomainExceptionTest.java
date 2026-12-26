package com.blossom.ecommerce.domain.exception;

import static org.assertj.core.api.Assertions.assertThat;

import com.blossom.ecommerce.domain.model.order.OrderStatus;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DomainExceptionTest {

	@Test
	void eachExceptionHasACodeAndAClearMessage() {
		assertError(new InvalidFieldException("price", "must be more than 0"), "INVALID_FIELD",
				"price must be more than 0");
		assertError(new InsufficientStockException(UUID.randomUUID(), 5, 3), "INSUFFICIENT_STOCK",
				"has 3 units, but 5 were requested");
		assertError(new InvalidOrderStatusException(OrderStatus.PAID, OrderStatus.CANCELLED),
				"INVALID_ORDER_STATUS", "from PAID to CANCELLED");
		assertError(new EmailAlreadyInUseException(), "EMAIL_ALREADY_IN_USE", "already in use");
		assertError(new InvalidCredentialsException(), "INVALID_CREDENTIALS", "email or password is wrong");
		assertError(new ProductNotFoundException(UUID.randomUUID()), "PRODUCT_NOT_FOUND", "does not exist");
		assertError(new ProductInUseException(UUID.randomUUID()), "PRODUCT_IN_USE", "is in an order");
		assertError(new DuplicateOrderException(), "DUPLICATE_ORDER", "sent twice at the same time");
		assertError(new IdempotencyKeyReusedException(UUID.randomUUID()), "IDEMPOTENCY_KEY_REUSED",
				"other products or quantities");
	}

	private static void assertError(DomainException error, String code, String detail) {
		assertThat(error.code()).isEqualTo(code);
		assertThat(error.getMessage()).contains(detail);
	}

}
