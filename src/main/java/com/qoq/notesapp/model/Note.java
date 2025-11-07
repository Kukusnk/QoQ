package com.qoq.notesapp.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Set;

@Document(collection = "notes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Note {

    @Id
    private String id;

    private String title;

    private LocalDateTime createdDate;

    private String text;

    private Set<TagType> tags;

    public enum TagType {
        BUSINESS,
        PERSONAL,
        IMPORTANT
    }
}