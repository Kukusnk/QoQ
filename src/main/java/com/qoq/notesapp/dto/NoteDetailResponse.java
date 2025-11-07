package com.qoq.notesapp.dto;

import com.qoq.notesapp.model.Note;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoteDetailResponse {
    private String id;
    private String title;
    private LocalDateTime createdDate;
    private String text;
    private Set<Note.TagType> tags;
}
