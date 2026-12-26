package com.blossom.ecommerce.infrastructure.web.dto;

import com.blossom.ecommerce.domain.model.product.Category;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** The data to add or change a product. The description and the image are optional. */
public record ProductRequest(
		@Schema(example = "Desk lamp")
		@NotBlank @Size(max = 255) @Pattern(regexp = SignUpRequest.NO_NULL_CHARACTER, message = SignUpRequest.NOT_ALLOWED) String name,
		@Schema(example = "A small lamp for your desk")
		@Pattern(regexp = SignUpRequest.NO_NULL_CHARACTER, message = SignUpRequest.NOT_ALLOWED) String description,
		@Schema(example = "19.90") @NotNull @Digits(integer = 10, fraction = 2) BigDecimal price,
		@Schema(example = "HOME") @NotNull Category category,
		@Schema(example = "10") @NotNull Integer stock,
		@Schema(example = "/images/products/desk-lamp.webp") String imageUrl) {

}
