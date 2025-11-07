package com.qoq.notesapp.repository;

import com.qoq.notesapp.model.Note;
import com.qoq.notesapp.model.Note.TagType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NoteRepository extends MongoRepository<Note, String> {

    Page<Note> findAllByOrderByCreatedDateDesc(Pageable pageable);

    Page<Note> findByTagsContainingOrderByCreatedDateDesc(TagType tag, Pageable pageable);
}
