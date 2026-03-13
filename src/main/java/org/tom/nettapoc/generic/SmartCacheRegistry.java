package org.tom.nettapoc.generic;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class SmartCacheRegistry {

    private final Map<Class<? extends Entity>, SmartCache<? extends Entity>> cache =
            new HashMap<>();

    @SuppressWarnings("unchecked")
    public <E extends Entity> SmartCache<E> getSmartCache(Class<E> entityClass) {
        return (SmartCache<E>)
                Objects.requireNonNull(
                        cache.get(entityClass),
                        "Searched for next existing cache type [%s]"
                                .formatted(entityClass.getName()));
    }

    public <E extends Entity> void register(SmartCache<E> smartCache) {
        cache.put(smartCache.getEntityClass(), smartCache);
    }
}
