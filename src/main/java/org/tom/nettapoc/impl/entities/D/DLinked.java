package org.tom.nettapoc.impl.entities.D;

import lombok.Getter;
import org.tom.nettapoc.generic.Entity;

@Getter
public class DLinked extends Entity {
    private final String value;

    protected DLinked(String id, Long sequence, String value) {
        super(id, sequence);
        this.value = value;
    }
}
