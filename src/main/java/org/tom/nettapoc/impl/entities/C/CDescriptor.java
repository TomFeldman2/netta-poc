package org.tom.nettapoc.impl.entities.C;


import org.tom.nettapoc.generic.Entity;
import org.tom.nettapoc.generic.EntityDescriptor;
import org.tom.nettapoc.impl.entities.D.DLinked;

import java.util.Map;
import java.util.Set;

public class CDescriptor implements EntityDescriptor<CLinked> {
    @Override
    public Class<CLinked> getEntityClass() {
        return CLinked.class;
    }

    @Override
    public boolean isMain() {
        return false;
    }

    @Override
    public Map<Class<? extends Entity>, Set<String>> getLinkedEntities(CLinked entity) {
        return Map.of(DLinked.class, Set.of(entity.getDid()));
    }
}
