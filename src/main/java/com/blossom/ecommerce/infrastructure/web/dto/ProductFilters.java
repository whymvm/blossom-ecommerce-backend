package com.blossom.ecommerce.infrastructure.web.dto;

import com.blossom.ecommerce.domain.model.product.Category;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

/** The query parameters of the search. All of them are optional. */
public record ProductFilters(
		@Pattern(regexp = SignUpRequest.NO_NULL_CHARACTER, message = SignUpRequest.NOT_ALLOWED) String name,
		Category category,
		@Digits(integer = 10, fraction = 2) BigDecimal minPrice,
		@Digits(integer = 10, fraction = 2) BigDecimal maxPrice) {

}
