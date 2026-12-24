package com.blossom.ecommerce.domain.model.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.blossom.ecommerce.domain.exception.InvalidFieldException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class PasswordTest {

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = { "", "         ", "1234567" })
	void rejectsAnEmptyOrShortPassword(String value) {
		assertInvalid(value);
	}

	@Test
	void countsTheMaximumInBytes() {
		assertThat(new Password("a".repeat(72)).value()).hasSize(72);
		assertInvalid("a".repeat(73));
		assertInvalid("ñ".repeat(37));
	}

	@Test
	void toStringHidesTheValue() {
		assertThat(new Password("my-password")).hasToString("Password[hidden]");
	}

	private static void assertInvalid(String value) {
		assertThatThrownBy(() -> new Password(value)).isInstanceOfSatisfying(InvalidFieldException.class,
				error -> assertThat(error.field()).isEqualTo("password"));
	}

}
