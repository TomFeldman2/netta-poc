package org.tom.nettapoc.impl.entities.B;

import lombok.Getter;
import org.tom.nettapoc.generic.Entity;

@Getter
public class BMain extends Entity {
    private final String name;
    private final String cid;
    private final String did;

    public BMain(String id, Long sequence, String name, String cid, String did) {
        super(id, sequence);
        this.name = name;
        this.cid = cid;
        this.did = did;
    }
}
