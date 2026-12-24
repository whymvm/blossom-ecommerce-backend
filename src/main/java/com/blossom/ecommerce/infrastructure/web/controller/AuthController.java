package com.blossom.ecommerce.infrastructure.web.controller;

import com.blossom.ecommerce.application.auth.LoginService;
import com.blossom.ecommerce.application.auth.RegisterCustomerService;
import com.blossom.ecommerce.infrastructure.web.dto.LoginRequest;
import com.blossom.ecommerce.infrastructure.web.dto.RegisterRequest;
import com.blossom.ecommerce.infrastructure.web.dto.TokenResponse;
import com.blossom.ecommerce.infrastructure.web.dto.UserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
class AuthController {

	private final RegisterCustomerService registerCustomer;

	private final LoginService loginService;

	@PostMapping("/register")
	@ResponseStatus(HttpStatus.CREATED)
	UserResponse register(@Valid @RequestBody RegisterRequest request) {
		return UserResponse.from(registerCustomer.register(request.name(), request.email(), request.password()));
	}

	@PostMapping("/login")
	TokenResponse login(@Valid @RequestBody LoginRequest request) {
		return TokenResponse.from(loginService.login(request.email(), request.password()));
	}

}
