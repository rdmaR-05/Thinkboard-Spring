package com.thinkboard.backend.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class CreateNoteRequest {
    private UUID boardId;
    private String content;
    private int posX;
    private int posY;
    private String color;
}
