package com.ntr.MSForm.auth;

import java.util.Locale;

import com.ntr.MSForm.auth.api.LoginRequest;
import com.ntr.MSForm.auth.api.TokenResponse;
import com.ntr.MSForm.people.Person;
import com.ntr.MSForm.people.PersonRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

	private final PersonRepository personRepository;
	private final PasswordEncoder passwordEncoder;
	private final TokenService tokenService;

	public AuthService(
			PersonRepository personRepository,
			PasswordEncoder passwordEncoder,
			TokenService tokenService) {
		this.personRepository = personRepository;
		this.passwordEncoder = passwordEncoder;
		this.tokenService = tokenService;
	}

	public TokenResponse signIn(LoginRequest request) {
		String email = request.email().trim().toLowerCase(Locale.ROOT);
		Person person = personRepository.findByEmailIgnoreCase(email)
				.filter(Person::isActive)
				.filter(candidate -> candidate.getPasswordHash() != null
						&& passwordEncoder.matches(request.password(), candidate.getPasswordHash()))
				.orElseThrow(InvalidCredentialsException::new);
		return tokenService.issue(person);
	}
}
