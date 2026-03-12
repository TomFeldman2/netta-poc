package org.tom.nettapoc.generic;

public class TestEntity extends Entity {
    private final String value;

    public TestEntity(String id, String value, Long sequence) {
        super(id, sequence);
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
