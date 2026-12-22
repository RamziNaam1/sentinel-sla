package com.sentinelsla.auth.entity;

/**
 * Rôles applicatifs embarqués dans le claim JWT "role" et convertis en
 * GrantedAuthority (ROLE_USER / ROLE_ADMIN) dans les autres microservices.
 */
public enum Role {
    USER,
    ADMIN
}
