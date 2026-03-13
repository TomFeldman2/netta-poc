package org.tom.nettapoc.impl.entities.A;

import org.tom.nettapoc.generic.Entity;
import org.tom.nettapoc.generic.EntityDescriptor;
import org.tom.nettapoc.impl.entities.C.CLinked;
import org.tom.nettapoc.impl.entities.D.DLinked;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ADescriptor implements EntityDescriptor<AMain> {
    @Override
    public Class<AMain> getEntityClass() {
        return AMain.class;
    }

    @Override
    public boolean isMain() {
        return true;
    }

    @Override
    public Map<Class<? extends Entity>, Set<String>> getLinkedEntities(AMain entity) {
        return Map.of(
                CLinked.class, extractCIds(entity),
                DLinked.class, extractDIds(entity)
        );
    }

    private static Set<String> extractCIds(AMain entity) {
        return new HashSet<>(entity.getCids());
    }

    private static Set<String> extractDIds(AMain entity) {
        return entity.getInners().stream()
                .flatMap(inner -> inner.dIds().stream())
                .collect(Collectors.toSet());
    }
}
