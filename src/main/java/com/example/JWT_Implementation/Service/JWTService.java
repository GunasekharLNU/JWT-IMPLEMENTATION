package com.example.JWT_Implementation.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JWTService {

    private final String secret = "T3stS3cr3tK3yF0rJWTImplem3ntat1onPurp0s3sOnl1yVeryLongKey";

    public String generateToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 60 * 60 * 1000))
                .signWith(getKey())
                .compact();
    }

    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String extractUsername(String token) {
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        try {
            return extractClaim(token, Claims::getSubject);
        } catch (io.jsonwebtoken.JwtException | IllegalArgumentException e) {
            // invalid token - return null so caller can handle unauthenticated requests
            return null;
        }
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimResolver) {
        // Use the updated parser API for JJWT 0.12.x
        final Claims claims = Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claimResolver.apply(claims);
    }

    public boolean validateToken(String token, String username) {
        if (token == null || username == null) return false;
        final String extractedUserName = extractUsername(token);
        if (extractedUserName == null) return false;
        return (extractedUserName.equals(username) && !isTokenExpired(token));
    }

    private boolean isTokenExpired(String token) {
        try {
            Date expiration = extractClaim(token, Claims::getExpiration);
            return expiration.before(new Date());
        } catch (io.jsonwebtoken.JwtException | IllegalArgumentException e) {
            // Treat invalid tokens as expired/invalid
            return true;
        }
    }
}