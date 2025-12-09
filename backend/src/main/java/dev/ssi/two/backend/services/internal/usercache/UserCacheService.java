package dev.ssi.two.backend.services.internal.usercache;

import dev.ssi.two.backend.entities.internal.UserCache;

public interface UserCacheService {
    UserCache save(UserCache userCache);

    UserCache delete(UserCache userCache);
}
