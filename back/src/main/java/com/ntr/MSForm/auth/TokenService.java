package com.ntr.MSForm.auth;

import java.time.Instant;
import java.util.List;

import com.ntr.MSForm.auth.api.TokenResponse;
import com.ntr.MSForm.people.Person;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

	private static final long TOKEN_LIFETIME_SECONDS = 900;

	private final JwtEncoder jwtEncoder;

	public TokenService(JwtEncoder jwtEncoder) {
		this.jwtEncoder = jwtEncoder;
	}

	public TokenResponse issue(Person person) {
		Instant now = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.subject(person.getId().toString())
				.issuedAt(now)
				.expiresAt(now.plusSeconds(TOKEN_LIFETIME_SECONDS))
				.claim("roles", List.of(person.getRole().name()))
				.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
		return new TokenResponse(token, "Bearer", TOKEN_LIFETIME_SECONDS);
	}
}
