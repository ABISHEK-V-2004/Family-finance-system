package com.familyfinance.common.jwt;

/**
 * Holds the shared JWT signing secret and expiration values.
 * Every service reads these from its own application.yml under the
 * "jwt.secret" / "jwt.expiration" keys - the secret MUST be identical
 * across services since Auth Service issues the token and every other
 * service validates it independently.
 */
public class JwtProperties {
    private String secret;
    private long expirationMs;
    private long refreshExpirationMs;

    public JwtProperties() {}

    public JwtProperties(String secret, long expirationMs, long refreshExpirationMs) {
        this.secret = secret;
        this.expirationMs = expirationMs;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    public String getSecret() { return secret; }
    public void setSecret(String secret) { this.secret = secret; }
    public long getExpirationMs() { return expirationMs; }
    public void setExpirationMs(long expirationMs) { this.expirationMs = expirationMs; }
    public long getRefreshExpirationMs() { return refreshExpirationMs; }
    public void setRefreshExpirationMs(long refreshExpirationMs) { this.refreshExpirationMs = refreshExpirationMs; }
}
