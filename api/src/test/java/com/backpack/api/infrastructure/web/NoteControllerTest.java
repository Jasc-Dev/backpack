package com.backpack.api.infrastructure.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class NoteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createThenListReturnsTheCreatedNote() throws Exception {
        var body = objectMapper.writeValueAsString(Map.of(
                "title", "Test Note",
                "path", "test-note.md",
                "content", "hello [[World]]"
        ));

        mockMvc.perform(post("/api/notes").contentType("application/json").content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Note"));

        mockMvc.perform(get("/api/notes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.title == 'Test Note')]").exists());
    }

    @Test
    void getUnknownNoteReturns404() throws Exception {
        mockMvc.perform(get("/api/notes/does-not-exist"))
                .andExpect(status().isNotFound());
    }
}
