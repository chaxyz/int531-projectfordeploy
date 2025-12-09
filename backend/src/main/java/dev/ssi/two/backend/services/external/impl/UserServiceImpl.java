package dev.ssi.two.backend.services.external.impl;

import dev.ssi.two.backend.entities.external.User;
import dev.ssi.two.backend.entities.internal.UserCache;
import dev.ssi.two.backend.exceptions.NotFoundException;
import dev.ssi.two.backend.exceptions.UnauthenticatedException;
import dev.ssi.two.backend.repositories.external.UserRepository;
import dev.ssi.two.backend.repositories.internal.UserCacheRepository;
import dev.ssi.two.backend.services.external.UserService;
import dev.ssi.two.backend.utils.ErrorMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserCacheRepository userCacheRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User findByOid(String oid) {
        User user = userRepository.findByOid(oid).orElse(null);
        if (user == null) {
            UserCache userCache = userCacheRepository.findById(oid).orElseThrow(() -> new NotFoundException(ErrorMessage.USER_NOT_FOUND.getMessage()));
            user = new User();
            user.setOid(userCache.getOid());
            user.setEmail(userCache.getEmail());
            user.setUsername(userCache.getUsername());
            user.setName(userCache.getName());
        }

        return user;
    }

    @Override
    public User findByEmail(String email) {
        return findByEmail(email, false);
    }

    @Override
    public User findByEmail(String email, boolean noCache) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null && !noCache) {
            UserCache userCache = userCacheRepository.findByEmail(email).orElseThrow(() -> new NotFoundException(ErrorMessage.USER_NOT_FOUND.getMessage()));
            user = new User();
            user.setOid(userCache.getOid());
            user.setEmail(userCache.getEmail());
            user.setUsername(userCache.getUsername());
            user.setName(userCache.getName());
        }

        if (user == null) {
            throw new NotFoundException(ErrorMessage.USER_NOT_FOUND.getMessage());
        }

        return user;
    }

    public void save(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
    }

    public User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || authentication.getPrincipal() == null) {
            throw new UnauthenticatedException(ErrorMessage.UNAUTHENTICATED.getMessage());
        }

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof User)) {
            throw new UnauthenticatedException(ErrorMessage.UNAUTHENTICATED.getMessage());
        }

        return (User) principal;
    }
}
