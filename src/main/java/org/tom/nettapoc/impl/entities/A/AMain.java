package org.tom.nettapoc.impl.entities.A;

import lombok.Getter;
import org.tom.nettapoc.generic.Entity;

import java.util.List;

@Getter
public class AMain extends Entity {
    private final String name;
    private final List<String> cids;
    private final List<Inner> inners;

    protected AMain(String id, Long sequence, String name, List<String> cids, List<Inner> inners) {
        super(id, sequence);
        this.name = name;
        this.cids = cids;
        this.inners = inners;
    }

    public record Inner(List<String> dIds) {}
}
