package org.tom.nettapoc.generic;

import java.util.Comparator;
import java.util.Objects;

public abstract class Entity implements Comparable<Entity> {
    public abstract Long getDataVersion();

    public abstract String getId();

    @Override
    public int compareTo(Entity other) {
        if (other.getId().equals(this.getId())) {
            return 0;
        }

        return Comparator.nullsFirst(Comparator.comparingLong(Entity::getDataVersion))
                .compare(this, other);
    }

    @SuppressWarnings("EqualsGetClass")
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (other == null || this.getClass() != other.getClass()) {
            return false;
        }

        return Objects.equals(((Entity) other).getId(), getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}
