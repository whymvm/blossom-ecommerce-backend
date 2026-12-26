package com.blossom.ecommerce.infrastructure.web.controller;

import com.blossom.ecommerce.application.order.CreateOrderUseCase;
import com.blossom.ecommerce.application.order.GetOrderHistoryUseCase;
import com.blossom.ecommerce.infrastructure.config.OpenApiConfiguration;
import com.blossom.ecommerce.infrastructure.web.dto.OrderRequest;
import com.blossom.ecommerce.infrastructure.web.dto.OrderResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** The user comes from the token, so nobody can see or create the orders of another person. */
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@SecurityRequirement(name = OpenApiConfiguration.BEARER_TOKEN)
class OrderController {

	private final CreateOrderUseCase createOrder;

	private final GetOrderHistoryUseCase getOrderHistory;

	/** One transaction for the stock, the order and its key, so that all are saved or none. */
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Transactional
	OrderResponse create(@AuthenticationPrincipal Jwt token, @Valid @RequestBody OrderRequest request,
			@RequestHeader(name = "Idempotency-Key", required = false) UUID idempotencyKey) {
		return OrderResponse.from(createOrder.run(userIdOf(token), request.toLines(), idempotencyKey));
	}

	@GetMapping
	List<OrderResponse> history(@AuthenticationPrincipal Jwt token) {
		return getOrderHistory.run(userIdOf(token)).stream().map(OrderResponse::from).toList();
	}

	private static UUID userIdOf(Jwt token) {
		return UUID.fromString(token.getSubject());
	}

}
