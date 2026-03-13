package org.tom.nettapoc.rc;

import java.util.HashMap;
import java.util.Map;
import org.tom.nettapoc.generic.Entity;
import org.tom.nettapoc.generic.EntityDescriptor;
import org.tom.nettapoc.generic.Interceptor;
import org.tom.nettapoc.generic.SmartCacheRegistry;

public class RCInterceptor<E extends Entity> implements Interceptor<E> {

    private final EntityDescriptor<E> descriptor;
    private final SmartCacheRegistry registry;

    public RCInterceptor(EntityDescriptor<E> descriptor, SmartCacheRegistry registry) {
        this.descriptor = descriptor;
        this.registry = registry;
    }

    @Override
    public void onCreate(E newEntity) {
        Map<Class<? extends Entity>, Map<String, Integer>> entityTypeToChanges = new HashMap<>();

        var linkedEntities = descriptor.getLinkedEntities(newEntity);
        for (var entry : linkedEntities.entrySet()) {
            Map<String, Integer> otherRc =
                    entityTypeToChanges.computeIfAbsent(entry.getKey(), k -> new HashMap<>());
            entry.getValue().forEach(id -> otherRc.put(id, otherRc.getOrDefault(id, 0) + 1));
        }
    }

    @Override
    public void onUpdate(E oldEntity, E newEntity) {}

    @Override
    public void onDelete(E entity) {}
}
