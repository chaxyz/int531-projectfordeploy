package dev.ssi.two.backend.filters;

import dev.ssi.two.backend.entities.external.User;
import dev.ssi.two.backend.models.AuthType;
import dev.ssi.two.backend.repositories.internal.TokenRepository;
import dev.ssi.two.backend.services.external.impl.UserDetailsServiceImpl;
import dev.ssi.two.backend.services.internal.auth.AzureService;
import dev.ssi.two.backend.services.internal.auth.JwtService;
import dev.ssi.two.backend.utils.Constant;
import dev.ssi.two.backend.utils.ErrorMessage;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final AzureService azureService;
    private final UserDetailsServiceImpl userDetailsService;
    private final TokenRepository tokenRepository;

    private static final Set<String> PUBLIC_ENDPOINTS = Set.of(Constant.PUBLIC_ENDPOINTS);

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return PUBLIC_ENDPOINTS.contains(request.getServletPath());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull FilterChain filterChain)
            throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        String authType = request.getHeader("Auth-Type");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        if ("AZURE".equals(authType)) {
            handleAzureAuth(request, response, filterChain, token);
        } else {
            handleLocalAuth(request, response, filterChain, token);
        }
    }

    private void handleAzureAuth(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain, String token)
            throws IOException, ServletException {
        User user = azureService.fetchUserDetails(token);

        if (user == null) {
            sendUnauthorizedResponse(response, ErrorMessage.TOKEN_INVALID.getMessage());
            return;
        }

        user.setAuthType(AuthType.AZURE);
        user.setAccessToken(token);
        setAuthentication(request, user);

        filterChain.doFilter(request, response);
    }

    private void handleLocalAuth(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain, String token)
            throws IOException, ServletException {
        String oid;
        try {
            oid = jwtService.extractOid(token);
        } catch (JwtException ex) {
            sendUnauthorizedResponse(response, ErrorMessage.TOKEN_INVALID.getMessage());
            return;
        }

        if (oid != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            User user = userDetailsService.loadUserByOid(oid);
            user.setAuthType(AuthType.LOCAL);
            user.setAccessToken(token);

            if (jwtService.validateAccessToken(token, user)) {
                setAuthentication(request, user);
            } else {
                sendUnauthorizedResponse(response, ErrorMessage.TOKEN_INVALID.getMessage());
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private void setAuthentication(HttpServletRequest request, User user) {
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authToken);
    }

    private void sendUnauthorizedResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getWriter().write(message);
    }
}