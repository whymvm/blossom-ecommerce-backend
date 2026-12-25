package com.blossom.ecommerce.application.product;

import com.blossom.ecommerce.domain.exception.ProductNotFoundException;
import com.blossom.ecommerce.domain.model.product.Product;
import com.blossom.ecommerce.domain.repository.ProductRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DeleteProductUseCase {

	private final ProductRepository products;

	public void run(UUID id) {
		Product product = products.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
		products.deleteById(product.id());
	}

}
