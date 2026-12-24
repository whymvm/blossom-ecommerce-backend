package com.blossom.ecommerce.infrastructure.persistence.adapter;

import com.blossom.ecommerce.TestcontainersConfiguration;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Runs the repositories with a real PostgreSQL. The tests have no transaction of their own, so each call to a
 * repository really commits, and each read really goes to the database.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@Import({ TestcontainersConfiguration.class, UserRepositoryAdapter.class, ProductRepositoryAdapter.class,
		OrderRepositoryAdapter.class })
@interface RepositoryTest {

}
