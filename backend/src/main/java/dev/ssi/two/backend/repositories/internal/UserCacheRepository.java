package dev.ssi.two.backend.repositories.internal;

import dev.ssi.two.backend.entities.internal.UserCache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserCacheRepository extends JpaRepository<UserCache, String> {
    Optional<UserCache> findByEmail(String email);
}
