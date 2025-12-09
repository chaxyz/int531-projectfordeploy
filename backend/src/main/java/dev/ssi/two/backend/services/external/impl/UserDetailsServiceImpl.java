package dev.ssi.two.backend.services.external.impl;

import dev.ssi.two.backend.entities.external.User;
import dev.ssi.two.backend.repositories.external.UserRepository;
import dev.ssi.two.backend.utils.ErrorMessage;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    public User loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(ErrorMessage.USER_NOT_FOUND.getMessage()));
    }

    public User loadUserByOid(String oid) throws UsernameNotFoundException {
        return userRepository.findByOid(oid)
                .orElseThrow(() -> new UsernameNotFoundException(ErrorMessage.USER_NOT_FOUND.getMessage()));
    }
}
