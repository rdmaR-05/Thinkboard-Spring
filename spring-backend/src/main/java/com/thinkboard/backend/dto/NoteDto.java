package com.thinkboard.backend.dto;

import com.thinkboard.backend.model.Note;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class NoteDto {
    private UUID id;
    private String content;
    private Integer posX;
    private Integer posY;
    private String color;
    private UUID authorId;
    private Instant createdAt;
    private Instant updatedAt;

    public static NoteDto fromEntity(Note note) {
        return NoteDto.builder()
                .id(note.getId())
                .content(note.getContent())
                .posX(note.getPosX())
                .posY(note.getPosY())
                .color(note.getColor())
                .authorId(note.getAuthor() != null ? note.getAuthor().getId() : null)
                .createdAt(note.getCreatedAt())
                .updatedAt(note.getUpdatedAt())
                .build();
    }
}
