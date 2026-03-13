package org.tom.nettapoc.generic;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;

/**
 * Thread-safe-versioned cache optimized for single writer thread and multiple concurrent readers.
 *
 * <p>Enforces monotonic dataVersion updates: any new update or delete must have version ≥ current
 * cache version or else throws.
 *
 * @param <E> Entity type implementing Entity
 */
public class Cache<E extends Entity> {

    private final Map<String, E> entitiesById = new HashMap<>();
    private final NavigableMap<Long, Set<String>> versionIndex = new TreeMap<>();

    private final Map<String, Long> deletedIdsToVersion = new HashMap<>();
    private final NavigableMap<Long, Set<String>> deletedIndex = new TreeMap<>();

    private final ReadWriteLock rwLock = new ReentrantReadWriteLock(true);

    private volatile Long currentVersion = 0L;

    private final Interceptor<E> interceptor;

    public Cache(Interceptor<E> interceptor) {
        this.interceptor = interceptor;
    }

    public Cache() {
        this(Interceptor.noOp());
    }

    public void applyDeltaToCache(CacheDelta<E> delta) {
        Long responseVersion = delta.nextDataVersion();
        checkVersion(responseVersion);

        safeWrite(
                () -> {
                    if (delta.data() != null) {
                        delta.data().forEach(this::add);
                    }

                    if (delta.deleted() != null) {
                        delta.deleted().forEach(id -> delete(id, responseVersion));
                    }

                    commit(responseVersion);
                });
    }

    /**
     * Add or update an entity with a version check.
     *
     * @throws IllegalArgumentException if entity's version < currentVersion
     */
    private void add(E entity) {
        String id = entity.getId();
        E prev = doRemoveFromCache(id);

        entitiesById.put(id, entity);
        versionIndex.computeIfAbsent(entity.getDataVersion(), k -> new HashSet<>()).add(id);

        if (prev == null) {
            interceptor.onCreate(entity);

        } else {
            interceptor.onUpdate(prev, entity);
        }
    }

    /**
     * Delete an entity by id with a version check.
     *
     * @throws IllegalArgumentException if deletionVersion < currentVersion
     */
    private void delete(String id, Long deletionVersion) {
        E entity = doRemoveFromCache(id);

        if (entity != null) {
            deletedIdsToVersion.put(id, deletionVersion);
            deletedIndex.computeIfAbsent(deletionVersion, k -> new HashSet<>()).add(id);
            interceptor.onDelete(entity);
        }
    }

    public void removeFromCache(String id) {
        safeWrite(() -> doRemoveFromCache(id));
    }

    private @Nullable E doRemoveFromCache(String id) {
        E oldEntity = entitiesById.remove(id);
        if (oldEntity != null) {
            Long oldVersion = oldEntity.getDataVersion();
            Set<String> ids = versionIndex.get(oldVersion);
            if (ids == null) {
                throw new IllegalStateException("missing ids for version " + oldVersion);
            }

            ids.remove(id);
            if (ids.isEmpty()) {
                versionIndex.remove(oldVersion);
            }
            return oldEntity;
        }

        Long oldVersion = deletedIdsToVersion.remove(id);
        if (oldVersion == null) {
            return oldEntity;
        }

        Set<String> ids = deletedIndex.get(oldVersion);
        if (ids == null) {
            throw new IllegalStateException("missing ids for version " + oldVersion);
        }

        ids.remove(id);
        if (ids.isEmpty()) {
            deletedIndex.remove(oldVersion);
        }

        return oldEntity;
    }

    public CacheDelta<E> getDelta(Long version) {
        return safeRead(
                () ->
                        new CacheDelta<>(
                                getEntitiesFromVersion(version),
                                getDeletedFromVersion(version),
                                currentVersion));
    }

    private List<E> getEntitiesFromVersion(Long fromVersion) {
        return versionIndex.tailMap(fromVersion, true).values().stream()
                .flatMap(Set::stream)
                .map(entitiesById::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private List<String> getDeletedFromVersion(Long fromVersion) {
        return deletedIndex.tailMap(fromVersion, true).values().stream()
                .flatMap(Set::stream)
                .collect(Collectors.toList());
    }

    /** Gets the current highest version in the cache. */
    public Long getCurrentVersion() {
        return currentVersion;
    }

    public void commit(Long newVersion) {
        currentVersion = newVersion;
    }

    private void checkVersion(Long newVersion) {
        if (newVersion.compareTo(currentVersion) < 0) {
            throw new IllegalArgumentException(
                    "New version "
                            + newVersion
                            + " is older than current cache version "
                            + currentVersion);
        }
    }

    public Optional<E> getById(String id) {
        return safeRead(() -> Optional.ofNullable(entitiesById.get(id)));
    }

    private void safeWrite(Runnable writer) {
        rwLock.writeLock().lock();
        try {
            writer.run();
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    private <R> R safeRead(Supplier<R> reader) {
        rwLock.readLock().lock();
        try {
            return reader.get();
        } finally {
            rwLock.readLock().unlock();
        }
    }
}
