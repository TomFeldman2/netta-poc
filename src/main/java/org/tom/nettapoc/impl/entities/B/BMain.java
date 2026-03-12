package org.tom.nettapoc.impl.entities.B;

import lombok.Getter;
import org.tom.nettapoc.generic.Entity;

import java.util.List;

@Getter
public class BMain extends Entity {
    private final String name;
    private final String cid;
    private final String did;

    protected BMain(String id, Long sequence, String name, String cid, String did) {
        super(id, sequence);
        this.name = name;
        this.cid = cid;
        this.did = did;
    }
}
