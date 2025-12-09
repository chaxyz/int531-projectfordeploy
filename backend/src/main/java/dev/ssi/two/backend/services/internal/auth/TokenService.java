package dev.ssi.two.backend.services.internal.auth;

import dev.ssi.two.backend.entities.internal.Token;

public interface TokenService {
    Token findToken(String token);

    Token createToken(String userId);

    Token verifyToken(Token token);

    void deleteToken(Token token);
}
