package org.tom.nettapoc.generic;

public class TestEntity extends Entity {
    private final String id;
    private final String value;
    private final Long dataVersion;

    public TestEntity(String id, String value, Long dataVersion) {
        this.id = id;
        this.value = value;
        this.dataVersion = dataVersion;
    }

    @Override
    public Long getDataVersion() {
        return dataVersion;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getValue() {
        return value;
    }
}
