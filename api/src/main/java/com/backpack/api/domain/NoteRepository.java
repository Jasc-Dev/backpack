package com.backpack.api.domain;

import java.util.List;
import java.util.Optional;

/**
 * Persistence port for notes. The domain and application layers depend on
 * this interface, never on a concrete datastore — see
 * infrastructure/persistence/InMemoryNoteRepository for the Phase 0/1
 * implementation, which later phases replace with a Postgres/RDS or
 * DynamoDB-backed adapter (see ARCHITECTURE.md) without touching this
 * contract.
 */
public interface NoteRepository {

    List<Note> findAll();

    Optional<Note> findById(String id);

    Note save(Note note);

    void deleteById(String id);
}
