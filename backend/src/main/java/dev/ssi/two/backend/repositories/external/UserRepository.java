package dev.ssi.two.backend.repositories.external;

import dev.ssi.two.backend.entities.external.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByUsername(String username);

    Optional<User> findByOid(String oid);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);
}
