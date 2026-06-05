package com.eclespinosa.parkinglotmanagement.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.function.Function;

@Component
public class JwtUtil {

    private final String jwtSecret;
    private final Integer accessExpiryInSeconds;

    @Autowired
    public JwtUtil(
            @Value("${app.jwt.secret}") String jwtSecret,
            @Value("${app.jwt.access-expiry}") Integer accessExpiry
    ) {
        this.jwtSecret = jwtSecret;
        this.accessExpiryInSeconds = accessExpiry;
    }

    public String generateToken(UserDetails user) {
        var iat = System.currentTimeMillis();
        var exp = iat + (accessExpiryInSeconds * 1000L);
        return Jwts.builder()
                .subject(user.getUsername())
                .issuedAt(new Date(iat))
                .expiration(new Date(exp))
                .signWith(generateSecretKey())
                .compact();
    }

    public boolean isValid(String token) {
        if (token == null) {
            return false;
        }

        try {
            return !isTokenExpired(token);
        } catch (JwtException e) {
            return false;
        }
    }

    public String extractUsername(String token) {
        return extractClaims(token, Claims::getSubject);
    }

    private <T> T extractClaims(String token, Function<Claims, T> claimResolver) throws JwtException {
        Claims claims = Jwts
                .parser()
                .verifyWith(generateSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claimResolver.apply(claims);
    }

    private Date getTokenExpiration(String token) throws JwtException {
        return extractClaims(token, Claims::getExpiration);
    }

    private boolean isTokenExpired(String token) throws JwtException {
        return getTokenExpiration(token).before(new Date());
    }

    private SecretKey generateSecretKey() {
        byte[] keyBytes = Base64.getDecoder().decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
