package com.qoq.notesapp.controller;

import com.qoq.notesapp.dto.*;
import com.qoq.notesapp.model.Note.TagType;
import com.qoq.notesapp.service.NoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    @PostMapping
    public ResponseEntity<NoteDetailResponse> createNote(@Valid @RequestBody CreateNoteRequest request) {
        NoteDetailResponse response = noteService.createNote(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<NoteDetailResponse> updateNote(
            @PathVariable String id,
            @Valid @RequestBody UpdateNoteRequest request) {
        NoteDetailResponse response = noteService.updateNote(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable String id) {
        noteService.deleteNote(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<PageResponse<NoteListResponse>> listNotes(
            @RequestParam(required = false) TagType tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        PageResponse<NoteListResponse> response = noteService.listNotes(tag, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NoteDetailResponse> getNoteById(@PathVariable String id) {
        NoteDetailResponse response = noteService.getNoteById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/stats")
    public ResponseEntity<NoteStatsResponse> getNoteStats(@PathVariable String id) {
        NoteStatsResponse response = noteService.getNoteStats(id);
        return ResponseEntity.ok(response);
    }
}
