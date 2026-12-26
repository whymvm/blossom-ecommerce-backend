package com.blossom.ecommerce.infrastructure.persistence.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.blossom.ecommerce.domain.exception.EmailAlreadyInUseException;
import com.blossom.ecommerce.domain.model.user.Admin;
import com.blossom.ecommerce.domain.model.user.Customer;
import com.blossom.ecommerce.domain.model.user.User;
import com.blossom.ecommerce.domain.repository.UserRepository;
import com.blossom.ecommerce.infrastructure.persistence.repository.UserJpaRepository;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

@RepositoryTest
class UserRepositoryAdapterTest {

	private static final Instant CREATED_AT = Instant.parse("2026-01-01T10:00:00Z");

	private static final Instant LATER = Instant.parse("2026-01-02T10:00:00Z");

	private final Customer customer = Customer.signUp("Ana", "ana@shop.com", "hash", CREATED_AT);

	@Autowired
	private UserRepository users;

	@Autowired
	private UserJpaRepository table;

	@Autowired
	private JdbcClient sql;

	@AfterEach
	void clean() {
		table.deleteAll();
	}

	@Test
	void savesAndReadsACustomerAndAnAdmin() {
		Admin admin = Admin.create("Luis", "luis@shop.com", "hash", CREATED_AT);
		users.save(customer);
		users.save(admin);

		User readCustomer = users.findById(customer.id()).orElseThrow();
		User readAdmin = users.findById(admin.id()).orElseThrow();

		assertThat(readCustomer).isInstanceOf(Customer.class).usingRecursiveComparison().isEqualTo(customer);
		assertThat(readAdmin).isInstanceOf(Admin.class).usingRecursiveComparison().isEqualTo(admin);
		assertThat(roleInTheTable(customer)).isEqualTo("CUSTOMER");
		assertThat(roleInTheTable(admin)).isEqualTo("ADMIN");
	}

	@Test
	void findsAUserByEmailInAnyCase() {
		users.save(customer);

		assertThat(users.findByEmail(" ANA@shop.com ")).contains(customer);
		assertThat(users.findByEmail("eva@shop.com")).isEmpty();
		assertThat(users.findById(UUID.randomUUID())).isEmpty();
	}

	@Test
	void savingAgainUpdatesTheSameUser() {
		users.save(customer);
		Customer renamed = customer.rename("Eva", LATER);

		users.save(renamed);

		assertThat(table.count()).isEqualTo(1);
		assertThat(users.findById(customer.id()).orElseThrow()).usingRecursiveComparison().isEqualTo(renamed);
	}

	@Test
	void theSameEmailFails() {
		users.save(customer);
		Customer sameEmail = Customer.signUp("Other", "ana@shop.com", "hash", CREATED_AT);

		assertThatThrownBy(() -> users.save(sameEmail)).isInstanceOf(EmailAlreadyInUseException.class);
	}

	private String roleInTheTable(User user) {
		return sql.sql("SELECT role FROM users WHERE id = ?").param(user.id()).query(String.class).single();
	}

}
