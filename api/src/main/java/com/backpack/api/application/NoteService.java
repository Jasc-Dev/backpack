package com.backpack.api.application;

import com.backpack.api.domain.Note;
import com.backpack.api.domain.NoteRepository;
import com.backpack.api.domain.WikiLinkParser;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Application-layer use cases for notes: create/update/list/search and
 * backlink resolution. Orchestrates the domain model against the
 * {@link NoteRepository} port; contains no Spring web or persistence
 * concerns itself.
 */
@Service
public class NoteService {

    private final NoteRepository repository;

    public NoteService(NoteRepository repository) {
        this.repository = repository;
    }

    public List<Note> listNotes() {
        return repository.findAll();
    }

    public Optional<Note> getNote(String id) {
        return repository.findById(id);
    }

    public Note createNote(String title, String path, String content, Set<String> tags) {
        Instant now = Instant.now();
        Note note = new Note(
                UUID.randomUUID().toString(),
                title,
                path,
                content,
                tags,
                WikiLinkParser.extractTargets(content),
                now,
                now
        );
        return repository.save(note);
    }

    public Optional<Note> updateContent(String id, String content, Set<String> tags) {
        return repository.findById(id)
                .map(existing -> repository.save(existing.withContent(content, tags, Instant.now())));
    }

    public void deleteNote(String id) {
        repository.deleteById(id);
    }

    /** Notes whose content links to the given note's title — the "what links here" view. */
    public List<Note> backlinksFor(String noteId) {
        return repository.findById(noteId)
                .map(target -> repository.findAll().stream()
                        .filter(n -> !n.id().equals(target.id()))
                        .filter(n -> n.links().contains(target.title()))
                        .toList())
                .orElse(List.of());
    }

    /** Naive substring search over title and content. Replace with full-text search in Phase 2. */
    public List<Note> search(String query) {
        String needle = query.toLowerCase();
        return repository.findAll().stream()
                .filter(n -> n.title().toLowerCase().contains(needle)
                        || n.content().toLowerCase().contains(needle))
                .toList();
    }
}
