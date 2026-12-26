package com.blossom.ecommerce.domain.auth;

import com.blossom.ecommerce.domain.model.user.User;

@FunctionalInterface
public interface SignUp {

	User signUp(String name, String email, String password);

}
