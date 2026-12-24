package com.blossom.ecommerce.domain.repository;

import com.blossom.ecommerce.domain.model.user.User;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

	User save(User user);

	Optional<User> findById(UUID id);

	Optional<User> findByEmail(String email);

	boolean existsByEmail(String email);

}
