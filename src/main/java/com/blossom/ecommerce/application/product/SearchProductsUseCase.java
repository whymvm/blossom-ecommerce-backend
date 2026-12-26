package com.blossom.ecommerce.application.product;

import com.blossom.ecommerce.domain.model.product.Category;
import com.blossom.ecommerce.domain.model.product.Product;
import com.blossom.ecommerce.domain.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SearchProductsUseCase {

	private final ProductRepository products;

	public List<Product> run(String name, Category category, BigDecimal minPrice, BigDecimal maxPrice) {
		return products.search(name, category, minPrice, maxPrice);
	}

}
