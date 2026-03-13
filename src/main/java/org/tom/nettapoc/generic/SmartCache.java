package org.tom.nettapoc.generic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.AccessLevel;
import lombok.Getter;

@Getter(AccessLevel.PACKAGE)
public class SmartCache<E extends Entity> {
    private final Cache<E> cache;
    private final EntityDescriptor<E> descriptor;
    private final Map<String, AtomicInteger> rc;
    private final SmartCacheRegistry registry;

    private SmartCache(EntityDescriptor<E> descriptor, SmartCacheRegistry registry) {
        this.cache = new Cache<>(Interceptor.noOp());
        this.descriptor = descriptor;
        this.rc = new ConcurrentHashMap<>();
        this.registry = registry;
    }

    public static <E extends Entity> SmartCache<E> create(
            SmartCacheRegistry registry, EntityDescriptor<E> descriptor) {
        SmartCache<E> cache = new SmartCache<>(descriptor, registry);
        registry.register(cache);
        return cache;
    }

    public void addDelta(CacheDelta<E> delta) {
        Map<Class<? extends Entity>, Map<String, Integer>> entityTypeToChanges = new HashMap<>();

        for (E entity : delta.data()) {
            var linkedEntities = descriptor.getLinkedEntities(entity);
            for (var entry : linkedEntities.entrySet()) {
                Map<String, Integer> otherRc =
                        entityTypeToChanges.computeIfAbsent(entry.getKey(), k -> new HashMap<>());
                entry.getValue().forEach(id -> otherRc.put(id, otherRc.getOrDefault(id, 0) + 1));
            }

            var oldLinkedEntities =
                    cache.getById(entity.getId())
                            .map(descriptor::getLinkedEntities)
                            .orElse(Map.of());
            for (var entry : oldLinkedEntities.entrySet()) {
                Map<String, Integer> otherRc =
                        entityTypeToChanges.computeIfAbsent(entry.getKey(), k -> new HashMap<>());
                entry.getValue().forEach(id -> otherRc.put(id, otherRc.getOrDefault(id, 0) - 1));
            }
        }

        for (String id : delta.deleted()) {
            var oldLinkedEntities =
                    cache.getById(id).map(descriptor::getLinkedEntities).orElse(Map.of());
            for (var entry : oldLinkedEntities.entrySet()) {
                Map<String, Integer> otherRc =
                        entityTypeToChanges.computeIfAbsent(entry.getKey(), k -> new HashMap<>());
                entry.getValue()
                        .forEach(
                                linkedId ->
                                        otherRc.put(
                                                linkedId, otherRc.getOrDefault(linkedId, 0) - 1));
            }
        }

        cache.applyDeltaToCache(delta);

        // todo: only on success
        List<Entity> recursiveDelete = new ArrayList<>();
        List<String> idsToDelete = new ArrayList<>();

        for (var entry : entityTypeToChanges.entrySet()) {
            SmartCache<? extends Entity> linkedSmartCache = registry.getSmartCache(entry.getKey());
            for (Map.Entry<String, Integer> change : entry.getValue().entrySet()) {
                String linkedId = change.getKey();
                boolean needToDelete = adjustRc(linkedId, change.getValue());
                if (needToDelete) {
                    linkedSmartCache.getCache().getById(linkedId).ifPresent(recursiveDelete::add);
                    idsToDelete.add(linkedId);
                }
            }
        }
    }

    private boolean adjustRc(String key, Integer value) {
        AtomicInteger val =
                rc.compute(
                        key,
                        (k, v) -> {
                            boolean exist = true;
                            if (v == null) {
                                exist = false;
                                v = new AtomicInteger(0);
                            }
                            int newVal = v.addAndGet(value);
                            if (exist && newVal <= 0) {
                                return null;
                            }
                            return v;
                        });

        return val == null;
    }

    public Class<? extends Entity> getEntityClass() {
        return descriptor.getEntityClass();
    }
}
