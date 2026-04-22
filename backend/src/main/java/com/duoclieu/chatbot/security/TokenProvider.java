package com.duoclieu.chatbot.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

@Component
public class TokenProvider {

    private static final Logger log = LoggerFactory.getLogger(TokenProvider.class);

    private final SecretKey key;
    private final long accessTokenExpiration;
    private final long refreshTokenExpiration;

    public TokenProvider(
            @Value("${app.jwt.secret}") String jwtSecret,
            @Value("${app.jwt.access-expiration}") long accessTokenExpiration,
            @Value("${app.jwt.refresh-expiration}") long refreshTokenExpiration) {
        // Pad secret to at least 256 bits for HS256
        String paddedSecret = jwtSecret;
        while (paddedSecret.length() < 44) { // 44 base64 chars = 264 bits
            paddedSecret += jwtSecret;
        }
        paddedSecret = paddedSecret.substring(0, Math.max(44, paddedSecret.length()));

        byte[] keyBytes;
        try {
            keyBytes = Decoders.BASE64.decode(paddedSecret);
        } catch (Exception e) {
            keyBytes = paddedSecret.getBytes();
        }
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.accessTokenExpiration = accessTokenExpiration;
        this.refreshTokenExpiration = refreshTokenExpiration;
    }

    public String generateAccessToken(Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return generateAccessToken(userDetails.getUsername());
    }

    public String generateAccessToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + accessTokenExpiration);

        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)
                .compact();
    }

    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claims.getSubject();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (io.jsonwebtoken.security.SecurityException ex) {
            log.error("Invalid JWT signature. token={}", maskToken(token), ex);
        } catch (MalformedJwtException ex) {
            log.error("Invalid JWT token format. token={}", maskToken(token), ex);
        } catch (ExpiredJwtException ex) {
            Date expiredAt = ex.getClaims() != null ? ex.getClaims().getExpiration() : null;
            long expiredMs = expiredAt != null ? Instant.now().toEpochMilli() - expiredAt.getTime() : -1;
            log.warn(
                    "Expired JWT token. token={}, expiredAt={}, expiredMs={}",
                    maskToken(token),
                    expiredAt,
                    expiredMs,
                    ex);
        } catch (UnsupportedJwtException ex) {
            log.error("Unsupported JWT token. token={}", maskToken(token), ex);
        } catch (IllegalArgumentException ex) {
            log.error("JWT claims string is empty. token={}", maskToken(token), ex);
        }
        return false;
    }

    private String maskToken(String token) {
        if (token == null || token.isBlank()) {
            return "<empty>";
        }
        if (token.length() <= 12) {
            return "***";
        }
        return token.substring(0, 6) + "..." + token.substring(token.length() - 4);
    }

    public long getAccessTokenExpiration() {
        return accessTokenExpiration;
    }

    public long getRefreshTokenExpiration() {
        return refreshTokenExpiration;
    }
}
