package com.qoq.notesapp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qoq.notesapp.dto.CreateNoteRequest;
import com.qoq.notesapp.dto.UpdateNoteRequest;
import com.qoq.notesapp.model.Note.TagType;
import com.qoq.notesapp.repository.NoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Set;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class NoteControllerTest {

    @Container
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:7.0");

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private NoteRepository noteRepository;

    @BeforeEach
    void setUp() {
        noteRepository.deleteAll();
    }

    @Test
    void createNote_WithValidData_ShouldReturnCreated() throws Exception {
        CreateNoteRequest request = CreateNoteRequest.builder()
                .title("Test Note")
                .text("This is a test note")
                .tags(Set.of(TagType.PERSONAL))
                .build();

        mockMvc.perform(post("/api/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("Test Note"))
                .andExpect(jsonPath("$.text").value("This is a test note"))
                .andExpect(jsonPath("$.tags[0]").value("PERSONAL"))
                .andExpect(jsonPath("$.createdDate").exists());
    }

    @Test
    void createNote_WithoutTitle_ShouldReturnBadRequest() throws Exception {
        CreateNoteRequest request = CreateNoteRequest.builder()
                .text("This is a test note")
                .build();

        mockMvc.perform(post("/api/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").value("Title is required"));
    }

    @Test
    void createNote_WithoutText_ShouldReturnBadRequest() throws Exception {
        CreateNoteRequest request = CreateNoteRequest.builder()
                .title("Test Note")
                .build();

        mockMvc.perform(post("/api/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.text").value("Text is required"));
    }

    @Test
    void updateNote_WithValidData_ShouldReturnUpdatedNote() throws Exception {
        CreateNoteRequest createRequest = CreateNoteRequest.builder()
                .title("Original Title")
                .text("Original text")
                .build();

        String noteId = mockMvc.perform(post("/api/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String id = objectMapper.readTree(noteId).get("id").asText();

        UpdateNoteRequest updateRequest = UpdateNoteRequest.builder()
                .title("Updated Title")
                .text("Updated text")
                .tags(Set.of(TagType.IMPORTANT))
                .build();

        mockMvc.perform(put("/api/notes/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"))
                .andExpect(jsonPath("$.text").value("Updated text"))
                .andExpect(jsonPath("$.tags[0]").value("IMPORTANT"));
    }

    @Test
    void deleteNote_WithValidId_ShouldReturnNoContent() throws Exception {
        CreateNoteRequest createRequest = CreateNoteRequest.builder()
                .title("To be deleted")
                .text("This will be deleted")
                .build();

        String noteId = mockMvc.perform(post("/api/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String id = objectMapper.readTree(noteId).get("id").asText();

        mockMvc.perform(delete("/api/notes/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/notes/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void listNotes_ShouldReturnPagedNotes() throws Exception {
        for (int i = 0; i < 15; i++) {
            CreateNoteRequest request = CreateNoteRequest.builder()
                    .title("Note " + i)
                    .text("Text " + i)
                    .build();

            mockMvc.perform(post("/api/notes")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)));
        }

        mockMvc.perform(get("/api/notes")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(10)))
                .andExpect(jsonPath("$.pageNumber").value(0))
                .andExpect(jsonPath("$.pageSize").value(10))
                .andExpect(jsonPath("$.totalElements").value(15))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void listNotes_WithTagFilter_ShouldReturnFilteredNotes() throws Exception {
        CreateNoteRequest businessNote = CreateNoteRequest.builder()
                .title("Business Note")
                .text("Business text")
                .tags(Set.of(TagType.BUSINESS))
                .build();

        CreateNoteRequest personalNote = CreateNoteRequest.builder()
                .title("Personal Note")
                .text("Personal text")
                .tags(Set.of(TagType.PERSONAL))
                .build();

        mockMvc.perform(post("/api/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(businessNote)));

        mockMvc.perform(post("/api/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(personalNote)));

        mockMvc.perform(get("/api/notes")
                        .param("tag", "BUSINESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title").value("Business Note"));
    }

    @Test
    void getNoteById_WithValidId_ShouldReturnNoteDetails() throws Exception {
        CreateNoteRequest request = CreateNoteRequest.builder()
                .title("Detailed Note")
                .text("This is the full text")
                .build();

        String noteId = mockMvc.perform(post("/api/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String id = objectMapper.readTree(noteId).get("id").asText();

        mockMvc.perform(get("/api/notes/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value("Detailed Note"))
                .andExpect(jsonPath("$.text").value("This is the full text"));
    }

    @Test
    void getNoteStats_ShouldReturnWordStatistics() throws Exception {
        CreateNoteRequest request = CreateNoteRequest.builder()
                .title("Stats Note")
                .text("note is just a note")
                .build();

        String noteId = mockMvc.perform(post("/api/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String id = objectMapper.readTree(noteId).get("id").asText();

        mockMvc.perform(get("/api/notes/" + id + "/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.wordStatistics.note").value(2))
                .andExpect(jsonPath("$.wordStatistics.is").value(1))
                .andExpect(jsonPath("$.wordStatistics.just").value(1))
                .andExpect(jsonPath("$.wordStatistics.a").value(1));
    }

    @Test
    void listNotes_ShouldShowNewestFirst() throws Exception {
        CreateNoteRequest oldNote = CreateNoteRequest.builder()
                .title("Old Note")
                .text("Old text")
                .build();

        mockMvc.perform(post("/api/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(oldNote)));

        Thread.sleep(100); // Small delay

        CreateNoteRequest newNote = CreateNoteRequest.builder()
                .title("New Note")
                .text("New text")
                .build();

        mockMvc.perform(post("/api/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newNote)));

        mockMvc.perform(get("/api/notes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("New Note"))
                .andExpect(jsonPath("$.content[1].title").value("Old Note"));
    }
}