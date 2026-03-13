package org.tom.nettapoc.impl.entities.A;

import java.util.List;
import lombok.Getter;
import org.tom.nettapoc.generic.Entity;

@Getter
public class AMain extends Entity {
    private final String name;
    private final List<String> cids;
    private final List<Inner> inners;

    public AMain(String id, Long sequence, String name, List<String> cids, List<Inner> inners) {
        super(id, sequence);
        this.name = name;
        this.cids = cids;
        this.inners = inners;
    }

    public record Inner(List<String> dIds) {}
}
