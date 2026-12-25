package com.blossom.ecommerce.application.product;

import com.blossom.ecommerce.domain.exception.ProductNotFoundException;
import com.blossom.ecommerce.domain.model.product.Product;
import com.blossom.ecommerce.domain.repository.ProductRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetProductUseCase {

	private final ProductRepository products;

	public Product run(UUID id) {
		return products.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
	}

}
