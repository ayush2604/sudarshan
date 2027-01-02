package com.trafficinspector.customer;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.trafficinspector.security.SecretTokens;

@Service
class LoginService {
    private final CustomerRepository customerRepository;
    private final LoginTokenRepository loginTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecretTokens secretTokens;

    LoginService(CustomerRepository customerRepository, LoginTokenRepository loginTokenRepository, PasswordEncoder passwordEncoder, SecretTokens secretTokens) {
        this.customerRepository = customerRepository;
        this.loginTokenRepository = loginTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.secretTokens = secretTokens;
    }

    LoginResponse login(LoginRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        StoredCredentials credentials = this.customerRepository.findByEmail(email).orElseThrow(() -> new InvalidCredentialsException());
        if(!this.passwordEncoder.matches(request.password(), credentials.passwordHash())) {
            throw new InvalidCredentialsException();
        }
        String token = secretTokens.generate();
        String tokenHash = secretTokens.hash(token);
        Instant expiresAt = Instant.now().plus(Duration.ofHours(24));
        loginTokenRepository.save(credentials.id(), tokenHash, expiresAt);
        return new LoginResponse(token, expiresAt);
    }
}
