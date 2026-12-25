package com.blossom.ecommerce.application.product;

import com.blossom.ecommerce.domain.exception.ProductNotFoundException;
import com.blossom.ecommerce.domain.model.product.Category;
import com.blossom.ecommerce.domain.model.product.Product;
import com.blossom.ecommerce.domain.repository.ProductRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UpdateProductUseCase {

	private final ProductRepository products;

	private final Clock clock;

	public Product run(UUID id, String name, String description, BigDecimal price, Category category, int stock,
			String imageUrl) {
		Product product = products.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
		return products.save(product.update(name, description, price, category, stock, imageUrl, clock.instant()));
	}
}
