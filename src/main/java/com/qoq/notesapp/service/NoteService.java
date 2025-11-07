package com.qoq.notesapp.service;

import com.qoq.notesapp.dto.*;
import com.qoq.notesapp.exception.NoteNotFoundException;
import com.qoq.notesapp.model.Note;
import com.qoq.notesapp.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteRepository noteRepository;

    public NoteDetailResponse createNote(CreateNoteRequest request) {
        Note note = Note.builder()
                .title(request.getTitle())
                .text(request.getText())
                .tags(request.getTags() != null ? request.getTags() : new HashSet<>())
                .createdDate(LocalDateTime.now())
                .build();

        Note savedNote = noteRepository.save(note);
        return mapToDetailResponse(savedNote);
    }

    public NoteDetailResponse updateNote(String id, UpdateNoteRequest request) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new NoteNotFoundException("Note not found with id: " + id));

        note.setTitle(request.getTitle());
        note.setText(request.getText());
        note.setTags(request.getTags() != null ? request.getTags() : new HashSet<>());

        Note updatedNote = noteRepository.save(note);
        return mapToDetailResponse(updatedNote);
    }

    public void deleteNote(String id) {
        if (!noteRepository.existsById(id)) {
            throw new NoteNotFoundException("Note not found with id: " + id);
        }
        noteRepository.deleteById(id);
    }

    public PageResponse<NoteListResponse> listNotes(Note.TagType tag, Pageable pageable) {
        Page<Note> notePage;

        if (tag != null) {
            notePage = noteRepository.findByTagsContainingOrderByCreatedDateDesc(tag, pageable);
        } else {
            notePage = noteRepository.findAllByOrderByCreatedDateDesc(pageable);
        }

        List<NoteListResponse> content = notePage.getContent().stream()
                .map(this::mapToListResponse)
                .collect(Collectors.toList());

        return PageResponse.<NoteListResponse>builder()
                .content(content)
                .pageNumber(notePage.getNumber())
                .pageSize(notePage.getSize())
                .totalElements(notePage.getTotalElements())
                .totalPages(notePage.getTotalPages())
                .build();
    }

    public NoteDetailResponse getNoteById(String id) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new NoteNotFoundException("Note not found with id: " + id));
        return mapToDetailResponse(note);
    }

    public NoteStatsResponse getNoteStats(String id) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new NoteNotFoundException("Note not found with id: " + id));

        Map<String, Long> wordStats = calculateWordStatistics(note.getText());

        return NoteStatsResponse.builder()
                .id(note.getId())
                .title(note.getTitle())
                .wordStatistics(wordStats)
                .build();
    }

    private Map<String, Long> calculateWordStatistics(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new LinkedHashMap<>();
        }

        String[] words = text.toLowerCase()
                .replaceAll("[^a-zA-Z0-9\\s]", " ")
                .split("\\s+");

        Map<String, Long> wordCount = Arrays.stream(words)
                .filter(word -> !word.isEmpty())
                .collect(Collectors.groupingBy(
                        word -> word,
                        Collectors.counting()
                ));

        return wordCount.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }

    private NoteListResponse mapToListResponse(Note note) {
        return NoteListResponse.builder()
                .id(note.getId())
                .title(note.getTitle())
                .createdDate(note.getCreatedDate())
                .build();
    }

    private NoteDetailResponse mapToDetailResponse(Note note) {
        return NoteDetailResponse.builder()
                .id(note.getId())
                .title(note.getTitle())
                .createdDate(note.getCreatedDate())
                .text(note.getText())
                .tags(note.getTags())
                .build();
    }
}
