package org.tom.nettapoc.impl.entities.B;

import java.util.Map;
import java.util.Set;
import org.tom.nettapoc.generic.Entity;
import org.tom.nettapoc.generic.EntityDescriptor;
import org.tom.nettapoc.impl.entities.C.CLinked;
import org.tom.nettapoc.impl.entities.D.DLinked;

public class BDescriptor implements EntityDescriptor<BMain> {
    @Override
    public Class<BMain> getEntityClass() {
        return BMain.class;
    }

    @Override
    public boolean isMain() {
        return true;
    }

    @Override
    public Map<Class<? extends Entity>, Set<String>> getLinkedEntities(BMain entity) {
        return Map.of(
                CLinked.class, Set.of(entity.getCid()),
                DLinked.class, Set.of(entity.getDid()));
    }
}
