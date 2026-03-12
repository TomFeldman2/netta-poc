package org.tom.nettapoc.impl.entities.D;


import org.tom.nettapoc.generic.EntityDescriptor;

public class DDescriptor implements EntityDescriptor<DLinked> {
    @Override
    public Class<DLinked> getEntityClass() {
        return DLinked.class;
    }

    @Override
    public boolean isMain() {
        return false;
    }
}
