package com.blossom.ecommerce.domain.auth;

@FunctionalInterface
public interface SignIn<T> {

	T signIn(String email, String password);

}
