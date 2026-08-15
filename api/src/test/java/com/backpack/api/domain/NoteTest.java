package com.backpack.api.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class NoteTest {

    @Test
    void withContentRecomputesLinksAndUpdatedAt() {
        Instant created = Instant.parse("2026-01-01T00:00:00Z");
        Note note = new Note("1", "Home", "home.md", "no links here", Set.of(), Set.of(), created, created);

        Instant updated = Instant.parse("2026-01-02T00:00:00Z");
        Note revised = note.withContent("now linking to [[Other Note]]", Set.of("tag1"), updated);

        assertThat(revised.links()).containsExactly("Other Note");
        assertThat(revised.tags()).containsExactly("tag1");
        assertThat(revised.updatedAt()).isEqualTo(updated);
        assertThat(revised.createdAt()).isEqualTo(created);
        assertThat(revised.id()).isEqualTo("1");
    }

    @Test
    void nullTagsAndLinksNormalizeToEmptySet() {
        Note note = new Note("1", "Home", "home.md", "content", null, null, Instant.now(), Instant.now());
        assertThat(note.tags()).isEmpty();
        assertThat(note.links()).isEmpty();
    }
}
