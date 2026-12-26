package com.blossom.ecommerce.infrastructure.config;

import com.blossom.ecommerce.application.product.CreateProductUseCase;
import com.blossom.ecommerce.application.product.DeleteProductUseCase;
import com.blossom.ecommerce.application.product.GetProductUseCase;
import com.blossom.ecommerce.application.product.SearchProductsUseCase;
import com.blossom.ecommerce.application.product.UpdateProductUseCase;
import com.blossom.ecommerce.domain.repository.ProductRepository;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class ProductConfiguration {

	@Bean
	CreateProductUseCase createProductUseCase(ProductRepository products, Clock clock) {
		return new CreateProductUseCase(products, clock);
	}

	@Bean
	UpdateProductUseCase updateProductUseCase(ProductRepository products, Clock clock) {
		return new UpdateProductUseCase(products, clock);
	}

	@Bean
	DeleteProductUseCase deleteProductUseCase(ProductRepository products) {
		return new DeleteProductUseCase(products);
	}

	@Bean
	GetProductUseCase getProductUseCase(ProductRepository products) {
		return new GetProductUseCase(products);
	}

	@Bean
	SearchProductsUseCase searchProductsUseCase(ProductRepository products) {
		return new SearchProductsUseCase(products);
	}

}
