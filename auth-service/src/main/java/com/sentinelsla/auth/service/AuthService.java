package com.sentinelsla.auth.service;

import com.sentinelsla.auth.dto.AuthResponse;
import com.sentinelsla.auth.dto.SigninRequest;
import com.sentinelsla.auth.dto.SignupRequest;
import com.sentinelsla.auth.dto.UserProfileResponse;
import com.sentinelsla.auth.entity.Role;
import com.sentinelsla.auth.entity.UserAccount;
import com.sentinelsla.auth.repository.UserAccountRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Couche métier de l'authentification :
 * applique le pattern DTO afin de ne jamais exposer directement l'entité UserAccount.
 */
@Service
public class AuthService {

    private final UserAccountRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserAccountRepository repository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("Un compte existe déjà avec cet email : " + normalizedEmail);
        }

        Role role = resolveRole(request.role());
        UserAccount account = new UserAccount(
                normalizedEmail,
                request.fullName().trim(),
                passwordEncoder.encode(request.password()),
                role
        );

        UserAccount saved = repository.save(account);
        String token = jwtService.generateToken(saved);
        return toAuthResponse(saved, token);
    }

    @Transactional(readOnly = true)
    public AuthResponse signin(SigninRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        UserAccount account = repository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new BadCredentialsException("Email ou mot de passe invalide"));

        if (!account.isEnabled() || !passwordEncoder.matches(request.password(), account.getPasswordHash())) {
            throw new BadCredentialsException("Email ou mot de passe invalide");
        }

        String token = jwtService.generateToken(account);
        return toAuthResponse(account, token);
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(String email) {
        UserAccount account = repository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable : " + email));
        return new UserProfileResponse(
                account.getId(),
                account.getEmail(),
                account.getFullName(),
                account.getRole().name(),
                account.isEnabled(),
                account.getCreatedAt()
        );
    }

    private Role resolveRole(String requestedRole) {
        if (requestedRole == null || requestedRole.isBlank()) {
            return Role.USER;
        }
        try {
            return Role.valueOf(requestedRole.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Rôle invalide (attendu : USER ou ADMIN)");
        }
    }

    private AuthResponse toAuthResponse(UserAccount account, String token) {
        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpirationSeconds(),
                account.getId(),
                account.getEmail(),
                account.getFullName(),
                account.getRole().name()
        );
    }
}
