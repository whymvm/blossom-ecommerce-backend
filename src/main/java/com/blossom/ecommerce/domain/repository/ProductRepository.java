package com.blossom.ecommerce.domain.repository;

import com.blossom.ecommerce.domain.model.product.Category;
import com.blossom.ecommerce.domain.model.product.Product;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository {

	Product save(Product product);

	Optional<Product> findById(UUID id);

	List<Product> search(String name, Category category, BigDecimal minPrice, BigDecimal maxPrice);

	void deleteById(UUID id);

}
