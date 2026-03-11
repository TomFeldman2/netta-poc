package org.tom.nettapoc.generic;

import java.util.List;

public record CacheDelta<E extends Entity>(
        List<E> data,
        List<String> deleted,
        Long nextDataVersion
) {
}