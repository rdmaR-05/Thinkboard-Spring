package com.thinkboard.backend.service;

import com.thinkboard.backend.model.Board;
import com.thinkboard.backend.model.Note;
import com.thinkboard.backend.model.User;
import com.thinkboard.backend.repository.BoardRepository;
import com.thinkboard.backend.repository.NoteRepository;
import com.thinkboard.backend.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.thinkboard.backend.dto.NoteDto;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteRepository noteRepository;
    private final BoardRepository boardRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    @CacheEvict(value = "boards", key = "#boardId")
    public Note createNote(UUID boardId, UUID authorId, String content, int posX, int posY, String color) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new EntityNotFoundException("Board not found"));
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new EntityNotFoundException("Author not found"));

        Note note = Note.builder()
                .board(board)
                .author(author)
                .content(content)
                .posX(posX)
                .posY(posY)
                .color(color)
                .build();
        Note savedNote = noteRepository.save(note);
        messagingTemplate.convertAndSend("/topic/board." + boardId, NoteDto.fromEntity(savedNote));
        return savedNote;
    }

    @Transactional(readOnly = true)
    public List<Note> getNotesByBoard(UUID boardId) {
        return noteRepository.findByBoardId(boardId);
    }

    @Transactional
    @CacheEvict(value = "boards", key = "#result.board.id")
    public Note updateNote(UUID noteId, String content, Integer posX, Integer posY, String color) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new EntityNotFoundException("Note not found"));

        if (content != null) note.setContent(content);
        if (posX != null) note.setPosX(posX);
        if (posY != null) note.setPosY(posY);
        if (color != null) note.setColor(color);
        Note savedNote = noteRepository.save(note);
        messagingTemplate.convertAndSend("/topic/board." + note.getBoard().getId(), NoteDto.fromEntity(savedNote));
        return savedNote;
    }

    @Transactional
    @CacheEvict(value = "boards", allEntries = true)
    public void deleteNote(UUID noteId) {
        if (!noteRepository.existsById(noteId)) {
            throw new EntityNotFoundException("Note not found");
        }
        Note note = noteRepository.findById(noteId).orElseThrow(() -> new EntityNotFoundException("Note not found"));
        noteRepository.deleteById(noteId);
        messagingTemplate.convertAndSend("/topic/board." + note.getBoard().getId(), "DELETED:" + noteId);
    }
}
