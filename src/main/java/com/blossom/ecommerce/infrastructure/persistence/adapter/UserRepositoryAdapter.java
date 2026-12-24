package com.blossom.ecommerce.infrastructure.persistence.adapter;

import com.blossom.ecommerce.domain.model.user.User;
import com.blossom.ecommerce.domain.repository.UserRepository;
import com.blossom.ecommerce.infrastructure.persistence.entity.UserJpaEntity;
import com.blossom.ecommerce.infrastructure.persistence.repository.UserJpaRepository;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
class UserRepositoryAdapter implements UserRepository {

	private final UserJpaRepository users;

	@Override
	@Transactional
	public User save(User user) {
		UserJpaEntity entity = users.findById(user.id()).orElseGet(() -> UserJpaEntity.fromDomain(user));
		entity.updateFrom(user);
		return users.save(entity).toDomain();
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

}
