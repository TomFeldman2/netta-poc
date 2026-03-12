package org.tom.nettapoc.impl.entities.C;

import lombok.Getter;
import org.tom.nettapoc.generic.Entity;

@Getter
public class CLinked extends Entity {
    private final String value;
    private final String did;

    protected CLinked(String id, Long sequence, String value, String did) {
        super(id, sequence);
        this.value = value;
        this.did = did;
    }
}
