package com.qoq.notesapp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoteStatsResponse {
    private String id;
    private String title;
    private Map<String, Long> wordStatistics;
}