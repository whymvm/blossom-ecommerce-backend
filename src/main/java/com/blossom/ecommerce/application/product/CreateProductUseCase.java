package com.blossom.ecommerce.application.product;

import com.blossom.ecommerce.domain.model.product.Category;
import com.blossom.ecommerce.domain.model.product.Product;
import com.blossom.ecommerce.domain.repository.ProductRepository;
import java.math.BigDecimal;
import java.time.Clock;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateProductUseCase {

	private final ProductRepository products;

	private final Clock clock;

	public Product run(String name, String description, BigDecimal price, Category category, int stock,
			String imageUrl) {
		return products.save(Product.create(name, description, price, category, stock, imageUrl, clock.instant()));
	}

}
