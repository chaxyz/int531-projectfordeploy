package dev.ssi.two.backend.services.internal.usercache.impl;

import dev.ssi.two.backend.entities.internal.UserCache;
import dev.ssi.two.backend.repositories.internal.UserCacheRepository;
import dev.ssi.two.backend.services.internal.usercache.UserCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserCacheServiceImpl implements UserCacheService {

    private final UserCacheRepository userCacheRepository;

    @Transactional
    @Override
    public UserCache save(UserCache userCache) {
        return userCacheRepository.save(userCache);
    }

    @Transactional
    @Override
    public UserCache delete(UserCache userCache) {
        userCacheRepository.delete(userCache);
        return userCache;
    }
}
