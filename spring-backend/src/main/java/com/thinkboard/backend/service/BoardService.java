package com.thinkboard.backend.service;

import com.thinkboard.backend.model.Board;
import com.thinkboard.backend.model.User;
import com.thinkboard.backend.repository.BoardRepository;
import com.thinkboard.backend.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BoardService {

    private final BoardRepository boardRepository;
    private final UserRepository userRepository;
    private final ExportBoardProducer exportBoardProducer;

    @Transactional
    public Board createBoard(String title, UUID ownerId) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new EntityNotFoundException("Owner not found"));

        Board board = Board.builder()
                .title(title)
                .owner(owner)
                .build();
        return boardRepository.save(board);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "boards", key = "#id")
    public Board getBoardById(UUID id) {
        return boardRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Board not found"));
    }

    @Transactional(readOnly = true)
    public List<Board> getBoardsByOwner(UUID ownerId) {
        return boardRepository.findByOwnerId(ownerId);
    }

    @Transactional
    @CacheEvict(value = "boards", key = "#id")
    public void deleteBoard(UUID id) {
        if (!boardRepository.existsById(id)) {
            throw new EntityNotFoundException("Board not found");
        }
        boardRepository.deleteById(id);
    }

    public void triggerBoardExport(UUID id, UUID userId) {
        Board board = getBoardById(id);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        exportBoardProducer.scheduleBoardExport(board.getId(), user.getEmail());
    }
}
