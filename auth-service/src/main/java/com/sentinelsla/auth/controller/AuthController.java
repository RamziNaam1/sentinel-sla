package com.sentinelsla.auth.controller;

import com.sentinelsla.auth.dto.AuthResponse;
import com.sentinelsla.auth.dto.SigninRequest;
import com.sentinelsla.auth.dto.SignupRequest;
import com.sentinelsla.auth.dto.UserProfileResponse;
import com.sentinelsla.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contrôleur REST d'authentification exposé derrière la Gateway sous /auth-service/api/auth.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Gestion des comptes utilisateurs et génération de jetons JWT")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    @Operation(summary = "Créer un compte utilisateur et recevoir un JWT")
    public ResponseEntity<AuthResponse> signup(@Valid @RequestBody SignupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.signup(request));
    }

    @PostMapping("/signin")
    @Operation(summary = "S'authentifier et recevoir un JWT")
    public ResponseEntity<AuthResponse> signin(@Valid @RequestBody SigninRequest request) {
        return ResponseEntity.ok(authService.signin(request));
    }

    @GetMapping("/me")
    @Operation(summary = "Consulter le profil de l'utilisateur authentifié via JWT")
    public ResponseEntity<UserProfileResponse> me(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(authService.getProfile(jwt.getSubject()));
    }
}
