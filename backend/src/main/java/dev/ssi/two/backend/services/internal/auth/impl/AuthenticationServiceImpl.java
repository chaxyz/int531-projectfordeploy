package dev.ssi.two.backend.services.internal.auth.impl;

import dev.ssi.two.backend.dtos.auth.AuthRequest;
import dev.ssi.two.backend.dtos.auth.AuthResponse;
import dev.ssi.two.backend.entities.external.User;
import dev.ssi.two.backend.entities.internal.Token;
import dev.ssi.two.backend.entities.internal.UserCache;
import dev.ssi.two.backend.exceptions.UnauthenticatedException;
import dev.ssi.two.backend.services.external.impl.UserDetailsServiceImpl;
import dev.ssi.two.backend.services.internal.auth.AuthenticationService;
import dev.ssi.two.backend.services.internal.auth.AzureService;
import dev.ssi.two.backend.services.internal.auth.JwtService;
import dev.ssi.two.backend.services.internal.auth.TokenService;
import dev.ssi.two.backend.services.internal.usercache.UserCacheService;
import dev.ssi.two.backend.utils.ErrorMessage;
import dev.ssi.two.backend.utils.Validator;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserDetailsServiceImpl userDetailsService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final AzureService azureService;
    private final TokenService tokenService;
    private final UserCacheService userCacheService;

    @Transactional
    @Override
    public AuthResponse login(AuthRequest request) {
        Validator.validateNotNull(request, ErrorMessage.BAD_REQUEST);

        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        User user = userDetailsService.loadUserByUsername(request.getUsername());
        if (user == null) throw new UnauthenticatedException(ErrorMessage.INVALID_PASSWORD.getMessage());

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = tokenService.createToken(user.getOid()).getToken();

        userCacheService.save(new UserCache(user.getOid(), user.getName(), user.getUsername(), user.getEmail()));

        return new AuthResponse(accessToken, refreshToken);
    }

    @Transactional
    @Override
    public void logout(HttpServletRequest request) {
        final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null) throw new UnauthenticatedException(ErrorMessage.UNAUTHENTICATED.getMessage());
        String refreshToken = authHeader.substring(7);

        Token token = tokenService.findToken(refreshToken);
        tokenService.deleteToken(token);

        SecurityContextHolder.clearContext();

        ResponseEntity.ok().build();
    }

    @Transactional
    @Override
    public AuthResponse refreshToken(HttpServletRequest request) {
        final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null) throw new UnauthenticatedException(ErrorMessage.UNAUTHENTICATED.getMessage());
        String refreshToken = authHeader.substring(7);

//        final String authType = request.getHeader("Auth-Type");
//        if (authType != null && authType.equals("AZURE")) {
//            return azureService.refreshAccessToken(refreshToken);
//        }

        Token token = tokenService.findToken(refreshToken);
        tokenService.verifyToken(token);

        User user = userDetailsService.loadUserByOid(token.getUserId());
        if (user != null) {
            String newRefreshToken = tokenService.createToken(user.getOid()).getToken();
            String accessToken = jwtService.generateAccessToken(user);

            tokenService.deleteToken(token);

            return new AuthResponse(accessToken, newRefreshToken);
        }

        throw new UnauthenticatedException(ErrorMessage.UNAUTHENTICATED.getMessage());
    }
}
