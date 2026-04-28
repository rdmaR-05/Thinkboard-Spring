package com.thinkboard.backend.controller;

import com.thinkboard.backend.dto.CreateNoteRequest;
import com.thinkboard.backend.dto.NoteDto;
import com.thinkboard.backend.dto.UpdateNoteRequest;
import com.thinkboard.backend.model.Note;
import com.thinkboard.backend.security.CustomUserDetails;
import com.thinkboard.backend.service.NoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    @PostMapping
    public ResponseEntity<NoteDto> createNote(@RequestBody CreateNoteRequest request,
                                              @AuthenticationPrincipal CustomUserDetails userDetails) {
        Note note = noteService.createNote(request.getBoardId(), userDetails.getId(),
                request.getContent(), request.getPosX(), request.getPosY(), request.getColor());
        return ResponseEntity.status(HttpStatus.CREATED).body(NoteDto.fromEntity(note));
    }

    @GetMapping("/board/{boardId}")
    public ResponseEntity<List<NoteDto>> getNotesByBoard(@PathVariable UUID boardId) {
        List<Note> notes = noteService.getNotesByBoard(boardId);
        List<NoteDto> dtos = notes.stream()
                .map(NoteDto::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/{id}")
    public ResponseEntity<NoteDto> updateNote(@PathVariable UUID id,
                                              @RequestBody UpdateNoteRequest request) {
        Note note = noteService.updateNote(id, request.getContent(), request.getPosX(), request.getPosY(), request.getColor());
        return ResponseEntity.ok(NoteDto.fromEntity(note));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable UUID id) {
        noteService.deleteNote(id);
        return ResponseEntity.noContent().build();
    }
}
