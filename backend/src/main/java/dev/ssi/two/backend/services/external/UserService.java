package dev.ssi.two.backend.services.external;

import dev.ssi.two.backend.entities.external.User;

public interface UserService {
    User findByOid(String oid);

    User findByEmail(String email);

    User findByEmail(String email, boolean noCache);

    User getAuthenticatedUser();
}
