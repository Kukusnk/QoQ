package com.qoq.notesapp.service;

import com.qoq.notesapp.dto.*;
import com.qoq.notesapp.exception.NoteNotFoundException;
import com.qoq.notesapp.model.Note;
import com.qoq.notesapp.model.Note.TagType;
import com.qoq.notesapp.repository.NoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NoteServiceTest {

    @Mock
    private NoteRepository noteRepository;

    @InjectMocks
    private NoteService noteService;

    private Note testNote;
    private CreateNoteRequest createRequest;
    private UpdateNoteRequest updateRequest;

    @BeforeEach
    void setUp() {
        testNote = Note.builder()
                .id("123")
                .title("Test Note")
                .text("This is a test note")
                .tags(Set.of(TagType.PERSONAL))
                .createdDate(LocalDateTime.now())
                .build();

        createRequest = CreateNoteRequest.builder()
                .title("New Note")
                .text("New note text")
                .tags(Set.of(TagType.BUSINESS))
                .build();

        updateRequest = UpdateNoteRequest.builder()
                .title("Updated Note")
                .text("Updated note text")
                .tags(Set.of(TagType.IMPORTANT))
                .build();
    }

    @Test
    void createNote_ShouldReturnCreatedNote() {
        when(noteRepository.save(any(Note.class))).thenReturn(testNote);

        NoteDetailResponse response = noteService.createNote(createRequest);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(testNote.getId());
        assertThat(response.getTitle()).isEqualTo(testNote.getTitle());
        verify(noteRepository, times(1)).save(any(Note.class));
    }

    @Test
    void updateNote_WithValidId_ShouldReturnUpdatedNote() {
        when(noteRepository.findById("123")).thenReturn(Optional.of(testNote));
        when(noteRepository.save(any(Note.class))).thenReturn(testNote);

        NoteDetailResponse response = noteService.updateNote("123", updateRequest);

        assertThat(response).isNotNull();
        verify(noteRepository, times(1)).findById("123");
        verify(noteRepository, times(1)).save(any(Note.class));
    }

    @Test
    void updateNote_WithInvalidId_ShouldThrowException() {
        when(noteRepository.findById("invalid")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> noteService.updateNote("invalid", updateRequest))
                .isInstanceOf(NoteNotFoundException.class)
                .hasMessageContaining("Note not found with id: invalid");
    }

    @Test
    void deleteNote_WithValidId_ShouldDeleteNote() {
        when(noteRepository.existsById("123")).thenReturn(true);
        doNothing().when(noteRepository).deleteById("123");

        noteService.deleteNote("123");

        verify(noteRepository, times(1)).existsById("123");
        verify(noteRepository, times(1)).deleteById("123");
    }

    @Test
    void deleteNote_WithInvalidId_ShouldThrowException() {
        when(noteRepository.existsById("invalid")).thenReturn(false);

        assertThatThrownBy(() -> noteService.deleteNote("invalid"))
                .isInstanceOf(NoteNotFoundException.class);
    }

    @Test
    void listNotes_WithoutTag_ShouldReturnPagedNotes() {
        List<Note> notes = Collections.singletonList(testNote);
        Page<Note> notePage = new PageImpl<>(notes);
        Pageable pageable = PageRequest.of(0, 10);

        when(noteRepository.findAllByOrderByCreatedDateDesc(pageable)).thenReturn(notePage);

        PageResponse<NoteListResponse> response = noteService.listNotes(null, pageable);

        assertThat(response).isNotNull();
        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getTotalElements()).isEqualTo(1);
        verify(noteRepository, times(1)).findAllByOrderByCreatedDateDesc(pageable);
    }

    @Test
    void listNotes_WithTag_ShouldReturnFilteredNotes() {
        List<Note> notes = Collections.singletonList(testNote);
        Page<Note> notePage = new PageImpl<>(notes);
        Pageable pageable = PageRequest.of(0, 10);

        when(noteRepository.findByTagsContainingOrderByCreatedDateDesc(TagType.PERSONAL, pageable))
                .thenReturn(notePage);

        PageResponse<NoteListResponse> response = noteService.listNotes(TagType.PERSONAL, pageable);

        assertThat(response).isNotNull();
        assertThat(response.getContent()).hasSize(1);
        verify(noteRepository, times(1))
                .findByTagsContainingOrderByCreatedDateDesc(TagType.PERSONAL, pageable);
    }

    @Test
    void getNoteById_WithValidId_ShouldReturnNote() {
        when(noteRepository.findById("123")).thenReturn(Optional.of(testNote));

        NoteDetailResponse response = noteService.getNoteById("123");

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo("123");
        assertThat(response.getTitle()).isEqualTo(testNote.getTitle());
    }

    @Test
    void getNoteById_WithInvalidId_ShouldThrowException() {
        when(noteRepository.findById("invalid")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> noteService.getNoteById("invalid"))
                .isInstanceOf(NoteNotFoundException.class);
    }

    @Test
    void getNoteStats_ShouldReturnWordStatistics() {
        Note noteWithText = Note.builder()
                .id("123")
                .title("Test")
                .text("note is just a note")
                .createdDate(LocalDateTime.now())
                .build();

        when(noteRepository.findById("123")).thenReturn(Optional.of(noteWithText));

        NoteStatsResponse response = noteService.getNoteStats("123");

        assertThat(response).isNotNull();
        assertThat(response.getWordStatistics()).isNotNull();
        assertThat(response.getWordStatistics().get("note")).isEqualTo(2);
        assertThat(response.getWordStatistics().get("is")).isEqualTo(1);
        assertThat(response.getWordStatistics().get("just")).isEqualTo(1);
        assertThat(response.getWordStatistics().get("a")).isEqualTo(1);

        List<Long> values = new ArrayList<>(response.getWordStatistics().values());
        assertThat(values).isSortedAccordingTo(Comparator.reverseOrder());
    }

    @Test
    void getNoteStats_WithEmptyText_ShouldReturnEmptyMap() {
        Note noteWithEmptyText = Note.builder()
                .id("123")
                .title("Test")
                .text("")
                .createdDate(LocalDateTime.now())
                .build();

        when(noteRepository.findById("123")).thenReturn(Optional.of(noteWithEmptyText));

        NoteStatsResponse response = noteService.getNoteStats("123");

        assertThat(response).isNotNull();
        assertThat(response.getWordStatistics()).isEmpty();
    }
}