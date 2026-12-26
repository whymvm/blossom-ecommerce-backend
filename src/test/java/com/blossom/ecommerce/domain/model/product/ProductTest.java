package com.blossom.ecommerce.domain.model.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.blossom.ecommerce.domain.exception.InsufficientStockException;
import com.blossom.ecommerce.domain.exception.InvalidFieldException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class ProductTest {

	private static final Instant CREATED_AT = Instant.parse("2026-01-01T10:00:00Z");

	private static final Instant LATER = Instant.parse("2026-01-02T10:00:00Z");

	private static final BigDecimal PRICE = new BigDecimal("19.90");

	private final Product lamp = Product.create(" Lamp ", null, PRICE, Category.HOME, 5, null, CREATED_AT);

	@Test
	void createCleansTheText() {
		assertThat(lamp.name()).isEqualTo("Lamp");
		assertThat(lamp.description()).isEmpty();
		assertThat(lamp.stock()).isEqualTo(5);
		assertThat(lamp.createdAt()).isEqualTo(CREATED_AT);
		assertThat(lamp.updatedAt()).isEqualTo(CREATED_AT);
	}

	@Test
	void createChecksEveryRule() {
		assertInvalidField("name", () -> Product.create(" ", "", PRICE, Category.HOME, 1, null, CREATED_AT));
		assertInvalidField("price", () -> Product.create("Lamp", "", null, Category.HOME, 1, null, CREATED_AT));
		assertInvalidField("category", () -> Product.create("Lamp", "", PRICE, null, 1, null, CREATED_AT));
		assertInvalidField("stock", () -> Product.create("Lamp", "", PRICE, Category.HOME, -1, null, CREATED_AT));
	}

	@ParameterizedTest
	@ValueSource(strings = { "0", "0.00", "-1" })
	void priceMustBeMoreThanZero(BigDecimal price) {
		assertInvalidField("price", () -> Product.create("Lamp", "", price, Category.HOME, 1, null, CREATED_AT));
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = { "https://photos.example.com/lamp.jpg?w=600&q=80", "/images/lamp.jpg" })
	void imageUrlIsOptionalAndCanBeAnHttpsUrlOrAPath(String imageUrl) {
		assertThat(withImage(imageUrl).imageUrl()).isEqualTo(imageUrl);
	}

	@ParameterizedTest
	@ValueSource(strings = { "", " ", "lamp.jpg", "http://example.com/lamp.jpg", "//example.com/lamp.jpg",
			"/\\example.com/lamp.jpg", "/\t/example.com/lamp.jpg", "https:///lamp.jpg", "https:lamp.jpg",
			"javascript:alert(1)", "data:image/png;base64,AAAA", "/lamp\u0000.jpg" })
	void imageUrlCannotBeAnythingElse(String imageUrl) {
		assertInvalidField("imageUrl", () -> withImage(imageUrl));
	}

	@Test
	void imageUrlHasAMaximumLength() {
		String longest = "/" + "a".repeat(2047);

		assertThat(withImage(longest).imageUrl()).isEqualTo(longest);
		assertInvalidField("imageUrl", () -> withImage(longest + "a"));
	}

	@Test
	void updateChangesOrRemovesTheImageAndTheStockKeepsIt() {
		Product withImage = withImage("/images/lamp.jpg");

		assertThat(withImage.decreaseStock(1, LATER).imageUrl()).isEqualTo("/images/lamp.jpg");
		assertThat(withImage.increaseStock(1, LATER).imageUrl()).isEqualTo("/images/lamp.jpg");
		assertThat(withImage.update("Lamp", "", PRICE, Category.HOME, 5, "/images/new.jpg", LATER).imageUrl())
			.isEqualTo("/images/new.jpg");
		assertThat(withImage.update("Lamp", "", PRICE, Category.HOME, 5, null, LATER).imageUrl()).isNull();
	}

	@Test
	void updateChangesTheDataAndKeepsTheId() {
		Product updated = lamp.update("Desk", "Oak", BigDecimal.TEN, Category.HOME, 8, null, LATER);

		assertThat(updated.id()).isEqualTo(lamp.id());
		assertThat(updated.stock()).isEqualTo(8);
		assertThat(updated.name()).isEqualTo("Desk");
		assertThat(lamp.name()).isEqualTo("Lamp");
		assertInvalidField("price", () -> lamp.update("Desk", "", BigDecimal.ZERO, Category.HOME, 8, null, LATER));
		assertInvalidField("stock", () -> lamp.update("Desk", "", PRICE, Category.HOME, -1, null, LATER));
	}

	@Test
	void decreaseStockCanUseTheLastUnitButNoMore() {
		assertThat(lamp.decreaseStock(5, LATER).stock()).isZero();
		assertThat(lamp.stock()).isEqualTo(5);
		assertThatThrownBy(() -> lamp.decreaseStock(6, LATER)).isInstanceOf(InsufficientStockException.class);
	}

	@Test
	void increaseStockAddsUnitsUpToTheLimit() {
		assertThat(lamp.increaseStock(3, LATER).stock()).isEqualTo(8);
		assertInvalidField("quantity", () -> lamp.increaseStock(Integer.MAX_VALUE, LATER));
	}

	@Test
	void everyChangeSetsOnlyTheUpdateTime() {
		List<Product> changed = List.of(lamp.update("Desk", "", PRICE, Category.HOME, 5, null, LATER),
				lamp.decreaseStock(1, LATER), lamp.increaseStock(1, LATER));

		assertThat(changed).isNotEmpty().allSatisfy(product -> {
			assertThat(product.createdAt()).isEqualTo(CREATED_AT);
			assertThat(product.updatedAt()).isEqualTo(LATER);
		});
	}

	@ParameterizedTest
	@ValueSource(ints = { 0, -1 })
	void stockChangesNeedAPositiveQuantity(int quantity) {
		assertInvalidField("quantity", () -> lamp.decreaseStock(quantity, LATER));
		assertInvalidField("quantity", () -> lamp.increaseStock(quantity, LATER));
	}

	private static Product withImage(String imageUrl) {
		return Product.create("Lamp", "", PRICE, Category.HOME, 5, imageUrl, CREATED_AT);
	}

	private static void assertInvalidField(String field, ThrowingCallable action) {
		assertThatThrownBy(action).isInstanceOfSatisfying(InvalidFieldException.class,
				error -> assertThat(error.field()).isEqualTo(field));
	}

}
