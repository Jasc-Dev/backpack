package com.backpack.api.infrastructure.persistence;

import com.backpack.api.domain.Note;
import com.backpack.api.domain.NoteRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Phase 0/1 implementation of {@link NoteRepository}: an in-memory map, so
 * the API is runnable and testable with zero external infrastructure.
 * Phase 4 (see docs/ROADMAP.md) replaces this with a Postgres/RDS-backed
 * adapter without changing the port or any application-layer code.
 */
@Repository
public class InMemoryNoteRepository implements NoteRepository {

    private final Map<String, Note> notes = new ConcurrentHashMap<>();

    @Override
    public List<Note> findAll() {
        return List.copyOf(notes.values());
    }

    @Override
    public Optional<Note> findById(String id) {
        return Optional.ofNullable(notes.get(id));
    }

    @Override
    public Note save(Note note) {
        notes.put(note.id(), note);
        return note;
    }

    @Override
    public void deleteById(String id) {
        notes.remove(id);
    }
}
