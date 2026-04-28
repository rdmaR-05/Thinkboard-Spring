package com.thinkboard.backend.controller;

import com.thinkboard.backend.dto.BoardDto;
import com.thinkboard.backend.dto.CreateBoardRequest;
import com.thinkboard.backend.model.Board;
import com.thinkboard.backend.security.CustomUserDetails;
import com.thinkboard.backend.service.BoardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/boards")
@RequiredArgsConstructor
public class BoardController {

    private final BoardService boardService;

    @PostMapping
    public ResponseEntity<BoardDto> createBoard(@RequestBody CreateBoardRequest request,
                                                @AuthenticationPrincipal CustomUserDetails userDetails) {
        Board board = boardService.createBoard(request.getTitle(), userDetails.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(BoardDto.fromEntity(board));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BoardDto> getBoard(@PathVariable UUID id) {
        Board board = boardService.getBoardById(id);
        return ResponseEntity.ok(BoardDto.fromEntity(board));
    }

    @GetMapping
    public ResponseEntity<List<BoardDto>> getMyBoards(@AuthenticationPrincipal CustomUserDetails userDetails) {
        List<Board> boards = boardService.getBoardsByOwner(userDetails.getId());
        List<BoardDto> dtos = boards.stream()
                .map(BoardDto::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBoard(@PathVariable UUID id) {
        boardService.deleteBoard(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/export")
    public ResponseEntity<Void> triggerExport(@PathVariable UUID id,
                                              @AuthenticationPrincipal CustomUserDetails userDetails) {
        boardService.triggerBoardExport(id, userDetails.getId());
        return ResponseEntity.accepted().build();
    }
}
