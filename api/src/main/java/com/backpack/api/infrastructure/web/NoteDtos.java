package com.backpack.api.infrastructure.web;

import com.backpack.api.domain.Note;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.util.List;
import java.util.Set;

/** Request/response shapes for the note endpoints. Kept separate from the domain model on purpose. */
public final class NoteDtos {

    private NoteDtos() {
    }

    public record CreateNoteRequest(
            @NotBlank String title,
            @NotBlank String path,
            String content,
            Set<String> tags
    ) {
    }

    public record UpdateNoteRequest(
            String content,
            Set<String> tags
    ) {
    }

    public record NoteSummaryResponse(
            String id,
            String title,
            String path,
            Instant updatedAt,
            Set<String> tags
    ) {
        public static NoteSummaryResponse from(Note note) {
            return new NoteSummaryResponse(note.id(), note.title(), note.path(), note.updatedAt(), note.tags());
        }
    }

    public record NoteDetailResponse(
            String id,
            String title,
            String path,
            String content,
            Set<String> tags,
            Instant updatedAt,
            List<String> outboundLinks,
            List<String> backlinks
    ) {
        public static NoteDetailResponse from(Note note, List<Note> backlinkNotes) {
            return new NoteDetailResponse(
                    note.id(),
                    note.title(),
                    note.path(),
                    note.content(),
                    note.tags(),
                    note.updatedAt(),
                    note.links().stream().toList(),
                    backlinkNotes.stream().map(Note::title).toList()
            );
        }
    }
}
