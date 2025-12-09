package dev.ssi.two.backend.services.internal.auth.impl;

import dev.ssi.two.backend.entities.internal.Token;
import dev.ssi.two.backend.exceptions.TokenExpiredException;
import dev.ssi.two.backend.exceptions.TokenValidationException;
import dev.ssi.two.backend.repositories.internal.TokenRepository;
import dev.ssi.two.backend.services.internal.auth.TokenService;
import dev.ssi.two.backend.utils.ErrorMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TokenServiceImpl implements TokenService {

    private final TokenRepository tokenRepository;

    @Value("${application.security.expiration.refresh-token}")
    private Long refreshTokenDurationMs;

    @Override
    public Token findToken(String token) {
        return tokenRepository.findByToken(token).orElseThrow(() -> new TokenValidationException(ErrorMessage.TOKEN_INVALID.getMessage()));
    }

    @Transactional
    @Override
    public Token createToken(String userId) {
        Optional<Token> oldRefreshToken = tokenRepository.findByUserId(userId);
        if (oldRefreshToken.isPresent()) {
            tokenRepository.deleteByUserId(userId);
        }

        Token refreshToken = new Token();

        refreshToken.setUserId(userId);
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshTokenDurationMs));
        refreshToken.setToken("itbkk-ssi2." + UUID.randomUUID() + "@" + UUID.randomUUID() + "@" + UUID.randomUUID());

        refreshToken = tokenRepository.save(refreshToken);
        return refreshToken;
    }

    @Override
    public Token verifyToken(Token token) {
        if (token.getExpiryDate().compareTo(Instant.now()) < 0) {
            tokenRepository.delete(token);
            throw new TokenExpiredException(ErrorMessage.TOKEN_EXPIRED.getMessage());
        }

        return token;
    }

    @Transactional
    @Override
    public void deleteToken(Token token) {
        tokenRepository.delete(token);
    }
}
