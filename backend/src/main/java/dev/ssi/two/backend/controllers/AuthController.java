package dev.ssi.two.backend.controllers;

import dev.ssi.two.backend.dtos.auth.AuthRequest;
import dev.ssi.two.backend.dtos.auth.AuthResponse;
import dev.ssi.two.backend.dtos.auth.AzureCallbackRequest;
import dev.ssi.two.backend.services.internal.auth.AuthenticationService;
import dev.ssi.two.backend.services.internal.auth.AzureService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AzureService azureService;
    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> authenticateAndGetToken(@Valid @RequestBody AuthRequest request) {
        AuthResponse response = authenticationService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        authenticationService.logout(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/token")
    public ResponseEntity<AuthResponse> refreshToken(HttpServletRequest request) {
        AuthResponse response = authenticationService.refreshToken(request);
        return ResponseEntity.ok(response);
    }

    @Deprecated
    @GetMapping("/oauth2/azure")
    public ResponseEntity<Void> azureLogin() {
        String url = azureService.generateAzureLoginUrl();
        return ResponseEntity.status(302)
                .header(HttpHeaders.LOCATION, url)
                .build();
    }

    @Deprecated
    @PostMapping("/oauth2/azure/callback")
    public ResponseEntity<AuthResponse> azureCallback(@Valid @RequestBody AzureCallbackRequest request) {
        AuthResponse response = azureService.exchangeAuthCodeForToken(request.getCode());
        return ResponseEntity.ok(response);
    }
}