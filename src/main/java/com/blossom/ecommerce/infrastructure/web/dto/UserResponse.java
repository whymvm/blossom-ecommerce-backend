package com.blossom.ecommerce.infrastructure.web.dto;

import com.blossom.ecommerce.domain.model.user.Role;
import com.blossom.ecommerce.domain.model.user.User;
import java.util.UUID;

public record UserResponse(UUID id, String name, String email, Role role) {

	public static UserResponse from(User user) {
		return new UserResponse(user.id(), user.name(), user.email(), user.role());
	}

}
