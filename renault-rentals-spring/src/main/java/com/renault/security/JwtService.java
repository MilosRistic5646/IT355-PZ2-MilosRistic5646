package com.renault.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {

    private final SecretKey key;
    private final long expirationMs;

    public JwtService(@Value("${app.jwt-secret}") String secret,
                      @Value("${app.jwt-expires}") String expires) {
        byte[] keyBytes = normalizeSecret(secret);
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.expirationMs = Duration.parse(expires).toMillis();
    }

    private static byte[] normalizeSecret(String secret) {
        if (secret == null || secret.isBlank()) {
            secret = "dev-secret-change-me";
        }
        // podrži format "base64:<...>"
        if (secret.startsWith("base64:")) {
            return Decoders.BASE64.decode(secret.substring("base64:".length()));
        }
        byte[] raw = secret.getBytes(StandardCharsets.UTF_8);
        // ako je < 32 bajta, SHA-256 -> 32 bajta
        if (raw.length < 32) {
            try {
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                return md.digest(raw);
            } catch (Exception e) {
                throw new IllegalStateException("Cannot init SHA-256", e);
            }
        }
        return raw;
    }

    public String generateToken(Map<String, Object> claims) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + expirationMs))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public Jws<Claims> parse(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
    }
}
