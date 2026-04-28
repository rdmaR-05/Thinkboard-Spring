package com.thinkboard.backend.dto;

import lombok.Data;

@Data
public class UpdateNoteRequest {
    private String content;
    private Integer posX;
    private Integer posY;
    private String color;
}
