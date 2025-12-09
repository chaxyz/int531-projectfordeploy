package dev.ssi.two.backend.entities.external;

import org.springframework.security.core.GrantedAuthority;

public enum UserRole implements GrantedAuthority {
    LECTURER, STAFF, STUDENT;

    @Override
    public String getAuthority() {
        return name();
    }
}
