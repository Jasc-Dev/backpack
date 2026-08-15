package com.backpack.api.infrastructure.web;

import com.backpack.api.application.NoteService;
import com.backpack.api.domain.Note;
import com.backpack.api.infrastructure.web.NoteDtos.CreateNoteRequest;
import com.backpack.api.infrastructure.web.NoteDtos.NoteDetailResponse;
import com.backpack.api.infrastructure.web.NoteDtos.NoteSummaryResponse;
import com.backpack.api.infrastructure.web.NoteDtos.UpdateNoteRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    public List<NoteSummaryResponse> listNotes() {
        return noteService.listNotes().stream().map(NoteSummaryResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<NoteDetailResponse> getNote(@PathVariable String id) {
        return noteService.getNote(id)
                .map(note -> NoteDetailResponse.from(note, noteService.backlinksFor(id)))
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<NoteSummaryResponse> createNote(@Valid @RequestBody CreateNoteRequest request) {
        Note note = noteService.createNote(
                request.title(),
                request.path(),
                request.content() == null ? "" : request.content(),
                request.tags() == null ? Set.of() : request.tags()
        );
        return ResponseEntity.ok(NoteSummaryResponse.from(note));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NoteSummaryResponse> updateNote(
            @PathVariable String id,
            @RequestBody UpdateNoteRequest request
    ) {
        return noteService.updateContent(id, request.content(), request.tags())
                .map(NoteSummaryResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable String id) {
        noteService.deleteNote(id);
        return ResponseEntity.noContent().build();
    }
}
