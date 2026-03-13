package org.tom.nettapoc.generic;

import java.util.Map;
import java.util.Set;

public interface EntityDescriptor<E extends Entity> {
    Class<E> getEntityClass();

    boolean isMain();

    default String getEntityName() {
        return getEntityClass().getSimpleName();
    }

    default Map<Class<? extends Entity>, Set<String>> getLinkedEntities(E entity) {
        return Map.of();
    }
}
