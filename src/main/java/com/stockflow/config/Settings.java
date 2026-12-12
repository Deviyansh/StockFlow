
package com.stockflow.config;

import java.util.Base64;

public record Settings(
        int port,
        String url,
        String user,
        String password,
        int poolSize,
        String jwtSecret,
        long jwtMinutes,
        long reservationMinutes,
        long expiryPollSeconds,
        String adminEmail,
        String adminPassword
) {
    public static Settings load() {
        String secret = env(
                "JWT_SECRET",
                "U3RvY2tGbG93LURldmVsb3BtZW50LVNlY3JldC1DaGFuZ2UtTWU="
        );

        if (Base64.getDecoder().decode(secret).length < 32) {
            throw new IllegalStateException(
                    "JWT_SECRET must decode to at least 32 bytes"
            );
        }

        return new Settings(
                Integer.parseInt(env("PORT", env("APP_PORT", "7070"))),
                env("DB_URL", "jdbc:postgresql://localhost:5432/stockflow"),
                env("DB_USER", "stockflow"),
                env("DB_PASSWORD", "stockflow_dev_password"),
                Integer.parseInt(env("DB_POOL_SIZE", "10")),
                secret,
                Long.parseLong(env("JWT_EXPIRATION_MINUTES", "60")),
                Long.parseLong(env("RESERVATION_MINUTES", "15")),
                Long.parseLong(env("EXPIRY_POLL_SECONDS", "15")),
                env("ADMIN_EMAIL", ""),
                env("ADMIN_PASSWORD", "")
        );
    }

    private static String env(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null || value.isBlank()
                ? defaultValue
                : value.trim();
    }
}
