package dev.ssi.two.backend.repositories.internal;

import dev.ssi.two.backend.entities.internal.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TokenRepository extends JpaRepository<Token, Integer> {
    Optional<Token> findByToken(String token);

    Optional<Token> findByUserId(String userId);

    boolean existsByToken(String token);

    @Modifying
    int deleteByUserId(String userId);
}
