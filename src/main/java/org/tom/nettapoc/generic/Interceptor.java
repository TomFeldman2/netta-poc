package org.tom.nettapoc.generic;

public interface Interceptor<E extends Entity> {
    void begin();
    void end();
    void onCreate(E newEntity);

    void onUpdate(E oldEntity, E newEntity);

    void onDelete(E entity);

    static <T extends Entity> Interceptor<T> noOp() {
        return new Interceptor<>() {
            @Override
            public void begin() {
            }

            @Override
            public void end() {
            }

            @Override
            public void onCreate(T newEntity) {
            }

            @Override
            public void onUpdate(T oldEntity, T newEntity) {
            }

            @Override
            public void onDelete(T entity) {
            }
        };
    }
}
