package com.blossom.ecommerce.infrastructure.web.controller;

import com.blossom.ecommerce.application.product.CreateProductUseCase;
import com.blossom.ecommerce.application.product.DeleteProductUseCase;
import com.blossom.ecommerce.application.product.GetProductUseCase;
import com.blossom.ecommerce.application.product.SearchProductsUseCase;
import com.blossom.ecommerce.application.product.UpdateProductUseCase;
import com.blossom.ecommerce.domain.model.product.Product;
import com.blossom.ecommerce.infrastructure.config.OpenApiConfiguration;
import com.blossom.ecommerce.infrastructure.web.dto.ProductFilters;
import com.blossom.ecommerce.infrastructure.web.dto.ProductRequest;
import com.blossom.ecommerce.infrastructure.web.dto.ProductResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** The access rules are in the security configuration: only an admin can add, change and delete. */
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
class ProductController {

	private final CreateProductUseCase createProduct;

	private final UpdateProductUseCase updateProduct;

	private final DeleteProductUseCase deleteProduct;

	private final GetProductUseCase getProduct;

	private final SearchProductsUseCase searchProducts;

	@PostMapping
	@SecurityRequirement(name = OpenApiConfiguration.BEARER_TOKEN)
	@ResponseStatus(HttpStatus.CREATED)
	ProductResponse create(@Valid @RequestBody ProductRequest request) {
		Product product = createProduct.run(request.name(), request.description(), request.price(),
				request.category(), request.stock(), request.imageUrl());
		return ProductResponse.from(product);
	}

	/** One transaction for the read and the save, so that a change by another person at the same time gives a conflict. */
	@PutMapping("/{id}")
	@SecurityRequirement(name = OpenApiConfiguration.BEARER_TOKEN)
	@Transactional
	ProductResponse update(@PathVariable UUID id, @Valid @RequestBody ProductRequest request) {
		Product product = updateProduct.run(id, request.name(), request.description(), request.price(),
				request.category(), request.stock(), request.imageUrl());
		return ProductResponse.from(product);
	}

	@DeleteMapping("/{id}")
	@SecurityRequirement(name = OpenApiConfiguration.BEARER_TOKEN)
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void delete(@PathVariable UUID id) {
		deleteProduct.run(id);
	}

	@GetMapping("/{id}")
	ProductResponse get(@PathVariable UUID id) {
		return ProductResponse.from(getProduct.run(id));
	}

	@GetMapping
	List<ProductResponse> search(@Valid @ModelAttribute @ParameterObject ProductFilters filters) {
		return searchProducts.run(filters.name(), filters.category(), filters.minPrice(), filters.maxPrice())
			.stream()
			.map(ProductResponse::from)
			.toList();
	}

}
