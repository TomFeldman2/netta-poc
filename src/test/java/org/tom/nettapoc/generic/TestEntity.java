package org.tom.nettapoc.generic;

import lombok.Getter;

@Getter
public class TestEntity extends Entity {
    private final String value;

    public TestEntity(String id, String value, Long sequence) {
        super(id, sequence);
        this.value = value;
    }

}
