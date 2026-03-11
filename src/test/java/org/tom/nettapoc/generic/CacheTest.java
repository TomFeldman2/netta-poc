package org.tom.nettapoc.generic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CacheTest {

    private Cache<TestEntity> cache;

    @BeforeEach
    void setUp() {
        cache = new Cache<>();
    }

    private CacheDelta<TestEntity> deltaWithData(
            List<TestEntity> data, List<String> deleted, Long version) {
        return new CacheDelta<>(data, deleted, version);
    }

    @Test
    void testInitialVersionIsZero() {
        assertThat(cache.getCurrentVersion()).isZero();
    }

    @Test
    void testAddSingleEntitySetsVersion() {
        cache.applyDeltaToCache(
                deltaWithData(List.of(new TestEntity("1", "A", 10L)), List.of(), 10L));

        CacheDelta<TestEntity> delta = cache.getDelta(0L);
        assertEquals(10, cache.getCurrentVersion());
        assertEquals(1, delta.data().size());
        assertEquals("A", delta.data().getFirst().getValue());
        assertTrue(delta.deleted().isEmpty());
    }

    @Test
    void testUpdateEntityIncreasesVersion() {
        cache.applyDeltaToCache(
                deltaWithData(List.of(new TestEntity("1", "A", 5L)), List.of(), 5L));
        cache.applyDeltaToCache(
                deltaWithData(List.of(new TestEntity("1", "B", 8L)), List.of(), 8L));

        CacheDelta<TestEntity> delta = cache.getDelta(0L);
        assertEquals(8, cache.getCurrentVersion());
        assertEquals(1, delta.data().size());
        assertEquals("B", delta.data().getFirst().getValue());
        assertTrue(delta.deleted().isEmpty());
    }

    @Test
    void testVersionRegressionOnUpdateThrows() {
        cache.applyDeltaToCache(
                deltaWithData(List.of(new TestEntity("1", "A", 10L)), List.of(), 10L));
        IllegalArgumentException ex =
                assertThrows(
                        IllegalArgumentException.class,
                        () ->
                                cache.applyDeltaToCache(
                                        deltaWithData(
                                                List.of(new TestEntity("1", "A", 9L)),
                                                List.of(),
                                                9L)));
        assertThat(ex.getMessage()).contains("older than current");
    }

    @Test
    void testVersionRegressionOnDeleteThrows() {
        cache.applyDeltaToCache(
                deltaWithData(List.of(new TestEntity("1", "A", 10L)), List.of(), 10L));
        IllegalArgumentException ex =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> cache.applyDeltaToCache(deltaWithData(List.of(), List.of("1"), 9L)));
        assertThat(ex.getMessage()).contains("older than current");
    }

    @Test
    void testDeleteRemovesEntity() {
        cache.applyDeltaToCache(
                deltaWithData(List.of(new TestEntity("1", "A", 3L)), List.of(), 3L));
        cache.applyDeltaToCache(deltaWithData(List.of(), List.of("1"), 4L));

        CacheDelta<TestEntity> delta = cache.getDelta(0L);
        assertEquals(4, cache.getCurrentVersion());
        assertTrue(delta.deleted().contains("1"));
        assertFalse(delta.data().stream().anyMatch(e -> e.getId().equals("1")));
        assertThat(cache.getById("1")).isEmpty();
    }

    @Test
    void testDeleteNonExistentAddsToDeletedIndex() {
        cache.applyDeltaToCache(deltaWithData(List.of(), List.of("999"), 5L));

        CacheDelta<TestEntity> delta = cache.getDelta(0L);
        assertEquals(5, cache.getCurrentVersion());
        assertTrue(delta.deleted().contains("999"));
    }

    @Test
    void testReAddAfterDelete() {
        cache.applyDeltaToCache(
                deltaWithData(List.of(new TestEntity("1", "A", 1L)), List.of(), 1L));
        cache.applyDeltaToCache(deltaWithData(List.of(), List.of("1"), 2L));
        cache.applyDeltaToCache(
                deltaWithData(List.of(new TestEntity("1", "B", 3L)), List.of(), 3L));

        CacheDelta<TestEntity> delta = cache.getDelta(0L);
        assertEquals(3, cache.getCurrentVersion());
        assertFalse(delta.deleted().contains("1"));
        assertThat(cache.getById("1"))
                .isPresent()
                .hasValueSatisfying(e -> assertThat(e.getValue()).isEqualTo("B"));
    }

    @Test
    void testMultipleEntitiesSameVersion() {
        cache.applyDeltaToCache(
                deltaWithData(
                        List.of(new TestEntity("1", "A", 5L), new TestEntity("2", "B", 5L)),
                        List.of(),
                        5L));

        CacheDelta<TestEntity> delta = cache.getDelta(0L);
        assertEquals(5, cache.getCurrentVersion());
        assertEquals(2, delta.data().size());
    }

    @Test
    void testGetDeltaFromFutureReturnsEmpty() {
        cache.applyDeltaToCache(
                deltaWithData(List.of(new TestEntity("1", "A", 1L)), List.of(), 1L));

        CacheDelta<TestEntity> delta = cache.getDelta(10L);
        assertTrue(delta.data().isEmpty());
        assertTrue(delta.deleted().isEmpty());
    }

    @Test
    void testDeletedRewrittenWithNewerVersion() {
        cache.applyDeltaToCache(deltaWithData(List.of(), List.of("1"), 5L));
        cache.applyDeltaToCache(deltaWithData(List.of(), List.of("1"), 6L)); // newer delete

        CacheDelta<TestEntity> delta = cache.getDelta(0L);
        assertEquals(1, delta.deleted().size());
        assertEquals("1", delta.deleted().getFirst());
    }

    @Test
    void testGetDeltaFromVersionBoundaryInclusive() {
        cache.applyDeltaToCache(deltaWithData(List.of(), List.of("1"), 5L));

        CacheDelta<TestEntity> delta = cache.getDelta(5L);
        assertTrue(delta.deleted().contains("1"));
    }

    @Test
    void testAddUpdatesVersionIndexCorrectly() {
        cache.applyDeltaToCache(
                deltaWithData(
                        List.of(new TestEntity("1", "A", 5L), new TestEntity("2", "B", 10L)),
                        List.of(),
                        10L));
        cache.applyDeltaToCache(
                deltaWithData(
                        List.of(new TestEntity("1", "C", 12L)), List.of(), 12L)); // update existing

        CacheDelta<TestEntity> delta = cache.getDelta(5L);
        assertEquals(2, delta.data().size());
        assertTrue(delta.data().stream().anyMatch(e -> e.getValue().equals("B")));
        assertTrue(delta.data().stream().anyMatch(e -> e.getValue().equals("C")));
    }

    @Test
    void testMultipleDeletesSameIdKeepsOnlyLatest() {
        cache.applyDeltaToCache(deltaWithData(List.of(), List.of("1"), 5L));
        cache.applyDeltaToCache(deltaWithData(List.of(), List.of("1"), 6L));

        CacheDelta<TestEntity> deltaFrom5 = cache.getDelta(5L);
        assertEquals(List.of("1"), deltaFrom5.deleted());

        CacheDelta<TestEntity> deltaFrom6 = cache.getDelta(6L);
        assertEquals(List.of("1"), deltaFrom6.deleted());

        CacheDelta<TestEntity> deltaFrom7 = cache.getDelta(7L);
        assertTrue(deltaFrom7.deleted().isEmpty(), "No deletions after version 6");
    }

    @Test
    void testUpdateAfterDeletionRemovesFromDeleted() {
        cache.applyDeltaToCache(deltaWithData(List.of(), List.of("1"), 5L));
        CacheDelta<TestEntity> deltaBefore = cache.getDelta(0L);
        assertTrue(deltaBefore.deleted().contains("1"));

        cache.applyDeltaToCache(
                deltaWithData(List.of(new TestEntity("1", "Restored", 6L)), List.of(), 6L));
        CacheDelta<TestEntity> deltaAfter = cache.getDelta(0L);
        assertFalse(deltaAfter.deleted().contains("1"));
        assertThat(cache.getById("1"))
                .isPresent()
                .hasValueSatisfying(e -> assertThat(e.getValue()).isEqualTo("Restored"));
    }

    @Test
    void testGetByIdReturnsNullForMissing() {
        assertThat(cache.getById("not-there")).isEmpty();
    }

    @Test
    void testReAddAfterDeleteRemovesFromDeletedIndex() {
        cache.applyDeltaToCache(deltaWithData(List.of(), List.of("reAddMe"), 10L));
        CacheDelta<TestEntity> deltaBefore = cache.getDelta(0L);
        assertTrue(deltaBefore.deleted().contains("reAddMe"));

        cache.applyDeltaToCache(
                deltaWithData(List.of(new TestEntity("reAddMe", "I’m Back", 11L)), List.of(), 11L));
        CacheDelta<TestEntity> deltaAfter = cache.getDelta(0L);
        assertFalse(deltaAfter.deleted().contains("reAddMe"));
        assertThat(cache.getById("reAddMe"))
                .isPresent()
                .hasValueSatisfying(e -> assertThat(e.getValue()).isEqualTo("I’m Back"));
    }

    @Test
    void testCheckVersionRejectsOlder() {
        cache.applyDeltaToCache(
                deltaWithData(List.of(new TestEntity("1", "A", 10L)), List.of(), 10L));
        IllegalArgumentException ex =
                assertThrows(
                        IllegalArgumentException.class,
                        () ->
                                cache.applyDeltaToCache(
                                        deltaWithData(
                                                List.of(new TestEntity("1", "B", 9L)),
                                                List.of(),
                                                9L)));
        assertThat(ex.getMessage()).contains("older than current");
    }

    @Test
    void testCheckVersionAcceptsEqualVersion() {
        cache.applyDeltaToCache(
                deltaWithData(List.of(new TestEntity("1", "A", 10L)), List.of(), 10L));
        cache.applyDeltaToCache(
                deltaWithData(
                        List.of(new TestEntity("1", "B", 10L)),
                        List.of(),
                        10L)); // equal version allowed

        assertThat(cache.getById("1"))
                .isPresent()
                .hasValueSatisfying(e -> assertThat(e.getValue()).isEqualTo("B"));
    }
}
