package com.blossom.ecommerce.infrastructure.persistence.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.blossom.ecommerce.domain.exception.DuplicateOrderException;
import com.blossom.ecommerce.domain.exception.ProductInUseException;
import com.blossom.ecommerce.domain.model.order.Order;
import com.blossom.ecommerce.domain.model.order.OrderItem;
import com.blossom.ecommerce.domain.model.product.Category;
import com.blossom.ecommerce.domain.model.product.Product;
import com.blossom.ecommerce.domain.model.user.Admin;
import com.blossom.ecommerce.domain.model.user.Customer;
import com.blossom.ecommerce.domain.repository.OrderRepository;
import com.blossom.ecommerce.domain.repository.ProductRepository;
import com.blossom.ecommerce.domain.repository.UserRepository;
import com.blossom.ecommerce.infrastructure.persistence.repository.OrderJpaRepository;
import com.blossom.ecommerce.infrastructure.persistence.repository.ProductJpaRepository;
import com.blossom.ecommerce.infrastructure.persistence.repository.UserJpaRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

@RepositoryTest
class OrderRepositoryAdapterTest {

	private static final Instant CREATED_AT = Instant.parse("2026-01-01T10:00:00Z");

	private static final Instant LATER = Instant.parse("2026-01-02T10:00:00Z");

	private final Customer customer = Customer.signUp("Ana", "ana@shop.com", "hash", CREATED_AT);

	private final Customer otherCustomer = Customer.signUp("Eva", "eva@shop.com", "hash", CREATED_AT);

	private final Product lamp = Product.create("Lamp", "", new BigDecimal("19.90"), Category.HOME, 5, null, CREATED_AT);

	private final Product novel = Product.create("Novel", "", new BigDecimal("5.05"), Category.BOOKS, 5, null, CREATED_AT);

	private final OrderItem lamps = OrderItem.of(lamp, 2);

	private final OrderItem book = OrderItem.of(novel, 1);

	private final Order order = customer.placeOrder(List.of(lamps, book), CREATED_AT);

	@Autowired
	private OrderRepository orders;

	@Autowired
	private UserRepository users;

	@Autowired
	private ProductRepository products;

	@Autowired
	private OrderJpaRepository orderTable;

	@Autowired
	private UserJpaRepository userTable;

	@Autowired
	private ProductJpaRepository productTable;

	@BeforeEach
	void saveCustomersAndProducts() {
		users.save(customer);
		users.save(otherCustomer);
		products.save(lamp);
		products.save(novel);
	}

	@AfterEach
	void clean() {
		orderTable.deleteAll();
		userTable.deleteAll();
		productTable.deleteAll();
	}

	@Test
	void savesAndReadsAnOrderWithTwoItems() {
		orders.save(order);

		assertThat(orders.findById(order.id())).contains(order);
		assertThat(orders.findById(UUID.randomUUID())).isEmpty();
	}

	@Test
	void savesAndReadsAnOrderOfAnAdmin() {
		Admin admin = Admin.create("Luis", "luis@shop.com", "hash", CREATED_AT);
		users.save(admin);
		Order adminOrder = admin.placeOrder(List.of(lamps), CREATED_AT);

		orders.save(adminOrder);

		assertThat(orders.findByCustomerId(admin.id())).containsExactly(adminOrder);
	}

	@Test
	void savingAPaidOrderKeepsItsItems() {
		orders.save(order);
		Order paid = order.markAsPaid(LATER);

		assertThat(orders.save(paid)).isEqualTo(paid);
		assertThat(orders.findById(order.id())).contains(paid);
	}

	@Test
	void findsOnlyTheOrdersOfTheCustomerAndTheNewestComesFirst() {
		Order newer = customer.placeOrder(List.of(book, lamps), LATER);
		orders.save(order);
		orders.save(newer);
		orders.save(otherCustomer.placeOrder(List.of(book), LATER));

		assertThat(orders.findByCustomerId(customer.id())).containsExactly(newer, order);
		assertThat(orders.findByCustomerId(UUID.randomUUID())).isEmpty();
	}

	@Test
	void findsAnOrderByItsCustomerAndKey() {
		UUID key = UUID.randomUUID();
		Order withKey = Order.create(customer.id(), List.of(lamps, book), key, CREATED_AT);
		orders.save(withKey);

		assertThat(orders.findByIdempotencyKey(customer.id(), key)).contains(withKey);
		assertThat(orders.findByIdempotencyKey(otherCustomer.id(), key)).isEmpty();
		assertThat(orders.findByIdempotencyKey(customer.id(), UUID.randomUUID())).isEmpty();
	}

	@Test
	void onlyOneOrderOfACustomerCanHaveTheSameKey() {
		UUID key = UUID.randomUUID();
		Order first = Order.create(customer.id(), List.of(lamps), key, CREATED_AT);
		orders.save(first);
		orders.save(Order.create(otherCustomer.id(), List.of(lamps), key, CREATED_AT));

		assertThatThrownBy(() -> orders.save(Order.create(customer.id(), List.of(lamps), key, LATER)))
			.isInstanceOf(DuplicateOrderException.class);
		assertThat(orders.findByCustomerId(customer.id())).containsExactly(first);
	}

	@Test
	void theOrderKeepsTheNameAndPriceWhenTheProductChanges() {
		orders.save(order);
		products.save(lamp.update("New lamp", "", BigDecimal.TEN, Category.HOME, 5, null, LATER));

		assertThat(orders.findById(order.id())).contains(order);
	}

	@Test
	void onlyAProductWithoutOrdersCanBeDeleted() {
		UUID soldId = lamp.id();
		orders.save(customer.placeOrder(List.of(lamps), CREATED_AT));

		assertThatThrownBy(() -> products.deleteById(soldId)).isInstanceOf(ProductInUseException.class);
		products.deleteById(novel.id());

		assertThat(products.findById(soldId)).contains(lamp);
		assertThat(products.findById(novel.id())).isEmpty();
	}

	@Test
	void anOrderNeedsACustomerAndProductsThatExist() {
		OrderItem unknownProduct = new OrderItem(UUID.randomUUID(), "Lamp", BigDecimal.TEN, 1);
		Order withoutProduct = customer.placeOrder(List.of(unknownProduct), CREATED_AT);
		Order withoutCustomer = Order.create(UUID.randomUUID(), List.of(lamps), CREATED_AT);

		assertThatThrownBy(() -> orders.save(withoutProduct)).isInstanceOf(DataIntegrityViolationException.class);
		assertThatThrownBy(() -> orders.save(withoutCustomer)).isInstanceOf(DataIntegrityViolationException.class);
	}

}
