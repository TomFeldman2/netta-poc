package org.tom.nettapoc.generic;

import org.junit.jupiter.api.Test;
import org.tom.nettapoc.impl.entities.A.ADescriptor;
import org.tom.nettapoc.impl.entities.A.AMain;
import org.tom.nettapoc.impl.entities.B.BDescriptor;
import org.tom.nettapoc.impl.entities.B.BMain;
import org.tom.nettapoc.impl.entities.C.CDescriptor;
import org.tom.nettapoc.impl.entities.C.CLinked;
import org.tom.nettapoc.impl.entities.D.DDescriptor;
import org.tom.nettapoc.impl.entities.D.DLinked;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;


class SmartCacheTest {
    SmartCacheRegistry registry = new SmartCacheRegistry();

    @Test
    void testRcPropagationAcrossLinkedEntities() {
        // Create caches for each entity type
        SmartCache<AMain> aCache = SmartCache.create(registry, new ADescriptor());
        SmartCache<BMain> bCache = SmartCache.create(registry, new BDescriptor());
        SmartCache<CLinked> cCache = SmartCache.create(registry, new CDescriptor());
        SmartCache<DLinked> dCache = SmartCache.create(registry, new DDescriptor());

        // Create linked entities
        DLinked d1 = new DLinked("D1", 0L, "");
        CLinked c1 = new CLinked("C1", 0L, "", "D1");
        BMain b1 = new BMain("B1", 0L, "", "C1", "D1");

        // AMain links to C1 and D1
        AMain a1 = new AMain("A1", 0L, "", List.of("C1"), List.of(new AMain.Inner(List.of("D1"))));


        // Apply delta through SmartCache (propagates RC)
        cCache.addDelta(new CacheDelta<>(List.of(c1), List.of(), 1L));
        dCache.addDelta(new CacheDelta<>(List.of(d1), List.of(), 1L));
        bCache.addDelta(new CacheDelta<>(List.of(b1), List.of(), 1L));
        aCache.addDelta(new CacheDelta<>(List.of(a1), List.of(), 1L));

        // Assert RC counts for linked entities
        assertThat(cCache.getRc()).containsKey("C1");
        assertThat(cCache.getRc().get("C1").get()).isEqualTo(2);
        assertThat(dCache.getRc()).containsKey("D1");
        assertThat(dCache.getRc().get("D1").get()).isEqualTo(3);

        // Remove A1 -> should decrement linked RCs
        aCache.addDelta(new CacheDelta<>(List.of(), List.of("A1"), 3L));

        assertThat(cCache.getRc()).containsKey("C1");
        assertThat(cCache.getRc().get("C1").get()).isEqualTo(1);
        assertThat(dCache.getRc()).containsKey("D1");
        assertThat(dCache.getRc().get("D1").get()).isEqualTo(2);

        bCache.addDelta(new CacheDelta<>(List.of(), List.of("B1"), 4L));

        assertThat(cCache.getRc()).doesNotContainKey("C1");
        assertThat(cCache.getCache().getById("C1")).isEmpty();

        assertThat(dCache.getRc()).doesNotContainKey("D1");
        assertThat(dCache.getCache().getById("D1")).isEmpty();
    }
}