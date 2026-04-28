package com.thinkboard.backend.dto;

import com.thinkboard.backend.model.Board;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class BoardDto {
    private UUID id;
    private String title;
    private UUID ownerId;
    private Instant createdAt;
    private Instant updatedAt;

    public static BoardDto fromEntity(Board board) {
        return BoardDto.builder()
                .id(board.getId())
                .title(board.getTitle())
                .ownerId(board.getOwner().getId())
                .createdAt(board.getCreatedAt())
                .updatedAt(board.getUpdatedAt())
                .build();
    }
}
