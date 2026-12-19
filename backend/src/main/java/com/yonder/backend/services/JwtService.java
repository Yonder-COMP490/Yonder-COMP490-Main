package com.yonder.backend.services;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

/**
 * Class name: JwtService
 * Date: 12/03/2026
 * Programmer: Christian Bartle
 * 
 * Description: Creates and validates JSON Web Tokens (JWTs) for
 * authentication. The signing secret and token lifetime are supplied through
 * application configuration.
 *
 * Functions:
 * - generateToken(UserDetails): Takes user details and returns a signed JWT.
 * - generateToken(Map<String, Object>, UserDetails): Takes additional claims
 *   and user details, and returns a signed JWT containing those claims.
 * - extractUsername(String): Takes a JWT and returns its subject (username).
 * - extractClaim(String, Function<Claims, T>): Takes a JWT and a claims
 *   resolver, and returns the resolved claim value.
 * - isTokenValid(String, UserDetails): Takes a JWT and user details, and
 *   returns true if the token subject matches the username and the token has
 *   not expired; otherwise returns false. Malformed or unverifiable tokens
 *   may raise a JWT parsing exception.
 * - getExpirationTime(): Returns the configured token lifetime in milliseconds.
 *
 * Data structures: Uses UserDetails for the authenticated user, a Map of
 * extra claims, JJWT Claims for token claims, Date values for issued and
 * expiration times, and a Key derived from the configured Base64 secret.
 *
 * Algorithm: Builds JWTs with the user's username as the subject, optional
 * extra claims, an issue time, and an expiration time, then signs them with
 * HMAC-SHA256. To read claims, it verifies the signature using the same key.
 * Token validity checks that the username matches and that the expiration
 * time has not passed. HMAC-SHA256 is used here as a symmetric signing
 * algorithm, so the same configured secret signs and verifies tokens.
 */
@Service
public class JwtService {
    @Value("${security.jwt.secret-key}")
    private String secretKey;

    @Value("${security.jwt.expiration-time}")
    private long jwtExpiration;

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return buildToken(extraClaims, userDetails, jwtExpiration);
    }

    public long getExpirationTime() {
        return jwtExpiration;
    }

    private String buildToken(
            Map<String, Object> extraClaims,
            UserDetails userDetails,
            long expiration
    ) {
        return Jwts
                .builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private Claims extractAllClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
