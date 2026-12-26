package com.blossom.ecommerce.infrastructure.web.controller;

import com.blossom.ecommerce.domain.auth.SignIn;
import com.blossom.ecommerce.domain.auth.SignUp;
import com.blossom.ecommerce.infrastructure.security.adapter.AccessToken;
import com.blossom.ecommerce.infrastructure.web.dto.SignInRequest;
import com.blossom.ecommerce.infrastructure.web.dto.SignUpRequest;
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

	private final SignUp signUp;

	private final SignIn<AccessToken> signIn;

	@PostMapping("/sign-up")
	@ResponseStatus(HttpStatus.CREATED)
	UserResponse signUp(@Valid @RequestBody SignUpRequest request) {
		return UserResponse.from(signUp.signUp(request.name(), request.email(), request.password()));
	}

	@PostMapping("/sign-in")
	TokenResponse signIn(@Valid @RequestBody SignInRequest request) {
		return TokenResponse.from(signIn.signIn(request.email(), request.password()));
	}

}
