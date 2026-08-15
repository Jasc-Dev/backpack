package com.backpack.api.application;

import com.backpack.api.domain.Note;
import com.backpack.api.infrastructure.persistence.InMemoryNoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class NoteServiceTest {

    private NoteService service;

    @BeforeEach
    void setUp() {
        service = new NoteService(new InMemoryNoteRepository());
    }

    @Test
    void createNoteExtractsLinksFromContent() {
        Note note = service.createNote("Home", "home.md", "See [[Other Note]]", Set.of());
        assertThat(note.links()).containsExactly("Other Note");
    }

    @Test
    void backlinksForReturnsNotesThatLinkToTheTarget() {
        Note target = service.createNote("Other Note", "other.md", "no links", Set.of());
        service.createNote("Home", "home.md", "See [[Other Note]]", Set.of());
        service.createNote("Unrelated", "unrelated.md", "no links here", Set.of());

        var backlinks = service.backlinksFor(target.id());

        assertThat(backlinks).extracting(Note::title).containsExactly("Home");
    }

    @Test
    void searchMatchesTitleOrContentCaseInsensitively() {
        service.createNote("Grocery List", "groceries.md", "milk, eggs, bread", Set.of());
        service.createNote("Trip Plan", "trip.md", "pack bread for the road", Set.of());

        assertThat(service.search("bread")).hasSize(2);
        assertThat(service.search("GROCERY")).hasSize(1);
        assertThat(service.search("nonexistent")).isEmpty();
    }
}
