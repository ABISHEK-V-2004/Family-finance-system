package com.familyfinance.common.constants;

/**
 * Only two roles exist in this system:
 *  - ADMIN: exactly one account, seeded once at startup by AdminBootstrap
 *           (auth-service). Never created through public registration.
 *  - MEMBER: every self-registered user, regardless of how many.
 */
public enum Role {
    ADMIN,
    MEMBER
}
