package com.blossom.ecommerce.application.port;

import com.blossom.ecommerce.application.auth.AccessToken;
import com.blossom.ecommerce.domain.model.user.User;
import java.time.Instant;

public interface TokenIssuer {

	/** Creates a token that says who the user is and which role they have. */
	AccessToken issue(User user, Instant now);

}
