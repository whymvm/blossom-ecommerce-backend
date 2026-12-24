package com.blossom.ecommerce.infrastructure.persistence.adapter;

import com.blossom.ecommerce.domain.exception.EmailAlreadyInUseException;
import com.blossom.ecommerce.domain.model.user.User;
import com.blossom.ecommerce.domain.repository.UserRepository;
import com.blossom.ecommerce.infrastructure.persistence.entity.UserJpaEntity;
import com.blossom.ecommerce.infrastructure.persistence.repository.UserJpaRepository;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.exception.ConstraintViolationException.ConstraintKind;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
class UserRepositoryAdapter implements UserRepository {

	private final UserJpaRepository users;

	/**
	 * Writes to the database at once. Then two people who register the same email at the same time get a clear
	 * error, because the email is unique in the table.
	 */
	@Override
	@Transactional
	public User save(User user) {
		UserJpaEntity entity = users.findById(user.id()).orElseGet(() -> UserJpaEntity.fromDomain(user));
		entity.updateFrom(user);
		try {
			return users.saveAndFlush(entity).toDomain();
		}
		catch (DataIntegrityViolationException error) {
			throw isDuplicate(error) ? new EmailAlreadyInUseException() : error;
		}
	}

	@Override
	public Optional<User> findById(UUID id) {
		return users.findById(id).map(UserJpaEntity::toDomain);
	}

	@Override
	public Optional<User> findByEmail(String email) {
		return users.findByEmail(User.normalizeEmail(email)).map(UserJpaEntity::toDomain);
	}

	@Override
	public boolean existsByEmail(String email) {
		return users.existsByEmail(User.normalizeEmail(email));
	}

	/** The email is the only unique value of a user, apart from the id. */
	private static boolean isDuplicate(DataIntegrityViolationException error) {
		return error.getCause() instanceof ConstraintViolationException violation
				&& violation.getKind() == ConstraintKind.UNIQUE;
	}

}
