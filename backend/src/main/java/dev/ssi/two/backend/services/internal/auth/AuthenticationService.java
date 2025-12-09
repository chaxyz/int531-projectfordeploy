package dev.ssi.two.backend.services.internal.auth;

import dev.ssi.two.backend.dtos.auth.AuthRequest;
import dev.ssi.two.backend.dtos.auth.AuthResponse;
import jakarta.servlet.http.HttpServletRequest;

public interface AuthenticationService {
    AuthResponse login(AuthRequest request);

    void logout(HttpServletRequest request);

    AuthResponse refreshToken(HttpServletRequest request);
}
