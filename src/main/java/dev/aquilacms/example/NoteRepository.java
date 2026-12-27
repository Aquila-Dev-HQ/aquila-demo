package dev.aquilacms.example;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data generates the implementation (save, findAll, ...) at startup. */
public interface NoteRepository extends JpaRepository<Note, Long> {}
