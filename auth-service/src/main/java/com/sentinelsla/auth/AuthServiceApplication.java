package com.sentinelsla.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Microservice de sécurité dédié (port 8081).
 * Gère l'inscription (sign up), l'authentification (sign in), le hachage BCrypt
 * des mots de passe et la génération/validation de jetons JWT (HS256 via Nimbus).
 */
@SpringBootApplication
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
