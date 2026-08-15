package com.backpack.api.infrastructure.web;

import com.backpack.api.application.NoteService;
import com.backpack.api.infrastructure.web.NoteDtos.NoteSummaryResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class SearchController {

    private final NoteService noteService;

    public SearchController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping("/api/search")
    public List<NoteSummaryResponse> search(@RequestParam("q") String query) {
        return noteService.search(query).stream().map(NoteSummaryResponse::from).toList();
    }
}
