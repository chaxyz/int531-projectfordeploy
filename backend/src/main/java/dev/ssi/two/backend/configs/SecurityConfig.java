package dev.ssi.two.backend.configs;

import dev.ssi.two.backend.filters.JwtAuthFilter;
import dev.ssi.two.backend.services.external.impl.UserDetailsServiceImpl;
import dev.ssi.two.backend.utils.Constant;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@AllArgsConstructor
public class SecurityConfig {
    private final JwtAuthFilter authFilter;
    private final UserDetailsServiceImpl userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)  // Disable CSRF protection if not needed
                .authorizeHttpRequests(authorize -> authorize
                        // Public access for GET requests to /v3/boards/**
                        .requestMatchers(HttpMethod.GET, "/v3/boards/**").permitAll()
                        // Require authentication for POST, PUT, PATCH, DELETE requests to /v3/boards/**
                        .requestMatchers(HttpMethod.POST, "/v3/boards/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/v3/boards/**").authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/v3/boards/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/v3/boards/**").authenticated()
                        // Public access for other specified endpoints
                        .requestMatchers(Constant.PUBLIC_ENDPOINTS).permitAll()
                        // All other requests require authentication
                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // Stateless session management
                .authenticationProvider(authenticationProvider()) // Set custom authentication provider
                .exceptionHandling(exception -> exception.authenticationEntryPoint((request, response, authException) -> response.setStatus(401)))  // Set 401 status code for unauthenticated requests
                .addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class);  // Add JWT filter before UsernamePasswordAuthenticationFilter

        return http.build();  // Build the security chain
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();  // Use Argon2 password encoder
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);  // Use custom UserDetailsService
        provider.setPasswordEncoder(passwordEncoder());  // Set password encoder
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();  // Return the AuthenticationManager
    }
}