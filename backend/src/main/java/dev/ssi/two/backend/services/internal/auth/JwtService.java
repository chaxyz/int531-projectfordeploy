package dev.ssi.two.backend.services.internal.auth;

import dev.ssi.two.backend.entities.external.User;
import dev.ssi.two.backend.exceptions.TokenExpiredException;
import dev.ssi.two.backend.exceptions.TokenValidationException;
import dev.ssi.two.backend.utils.ErrorMessage;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {

    // openssl rand -base64 32
    @Value("${application.security.jwt.secret-key}")
    private String accessTokenKey;

    @Value("${application.security.jwt.secret-key.refresh}")
    private String refreshTokenKey;

    @Value("${application.security.jwt.expiration}")
    private long accessTokenExpiration;

    public String generateAccessToken(User user) {
        return createToken(user, accessTokenExpiration, getAccessKey());
    }

    public boolean validateAccessToken(String token, User user) {
        if (user == null || token == null) return false;
        return user.getOid().equals(extractClaim(token, getAccessKey())) && !isTokenExpired(token, getAccessKey());
    }

    private String createToken(User user, long expiration, Key key) {
        Map<String, Object> claims = Map.of("iss", "https://intproj23.sit.kmutt.ac.th/ssi2", "oid", user.getOid(), "name", user.getName(), "email", user.getEmail(), "role", user.getRole().name());
        return buildToken(claims, user.getUsername(), expiration, key);
    }

    private <T> T extractClaim(String token, Key key) {
        return extractAllClaims(token, key).get("oid", (Class<T>) String.class);
    }

    @Deprecated
    public String extractOid(String token, boolean isRefresh) {
        return extractClaim(token, getAccessKey());
    }

    public String extractOid(String token) {
        return extractClaim(token, getAccessKey());
    }

    private Claims extractAllClaims(String token, Key key) {
        try {
            return Jwts.parser().setSigningKey(key).build().parseSignedClaims(token).getBody();
        } catch (ExpiredJwtException e) {
            throw new TokenExpiredException(ErrorMessage.TOKEN_EXPIRED.getMessage());
        } catch (JwtException e) {
            throw new TokenValidationException(ErrorMessage.TOKEN_INVALID.getMessage());
        }
    }

    private boolean isTokenExpired(String token, Key key) {
        return extractAllClaims(token, key).getExpiration().before(new Date());
    }

    private String buildToken(Map<String, Object> claims, String subject, long expiration, Key key) {
        return Jwts.builder().claims(claims).subject(subject).issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + expiration)).signWith(key).compact();
    }

    private Key getAccessKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(accessTokenKey));
    }
}
