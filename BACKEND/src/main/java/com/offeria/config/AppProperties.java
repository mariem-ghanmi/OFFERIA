package com.offeria.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.util.List;

/** Paramètres OFFERIA (préfixe « offeria »). */
@ConfigurationProperties(prefix = "offeria")
public record AppProperties(Jwt jwt, Crypto crypto, Cookie cookie, Cors cors, String frontendUrl, Security security,
                            Mail mail, Sms sms, Files files, Payment payment, boolean demoData) {
    public record Jwt(String secret, int accessTtlMinutes, int refreshTtlDays) {}
    public record Crypto(String key) {}
    public record Cookie(boolean secure, String sameSite) {}
    public record Cors(List<String> allowedOrigins) {}
    public record Security(int maxFailedLogins, int lockMinutes, int rateLimitPerMinute, int authRateLimitPerMinute) {}
    public record Mail(boolean enabled, String from) {}
    public record Sms(boolean enabled) {}
    public record Files(String uploadDir, long maxBytes, long maxPixels) {}
    public record Payment(String provider) {}
}
