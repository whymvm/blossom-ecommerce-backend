package com.blossom.ecommerce.infrastructure.web.dto;

import com.blossom.ecommerce.domain.model.product.Category;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** The data to add or change a product. The description and the image are optional. */
public record ProductRequest(
		@NotBlank @Size(max = 255) @Pattern(regexp = SignUpRequest.NO_NULL_CHARACTER, message = SignUpRequest.NOT_ALLOWED) String name,
		@Pattern(regexp = SignUpRequest.NO_NULL_CHARACTER, message = SignUpRequest.NOT_ALLOWED) String description,
		@NotNull @Digits(integer = 10, fraction = 2) BigDecimal price,
		@NotNull Category category,
		@NotNull Integer stock,
		String imageUrl) {

}
