package com.thinkboard.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExportBoardProducer {

    private final RabbitTemplate rabbitTemplate;
    public static final String EXPORT_EXCHANGE = "board.export.exchange";
    public static final String EXPORT_ROUTING_KEY = "board.export.key";

    @Async
    public void scheduleBoardExport(UUID boardId, String userEmail) {
        log.info("Scheduling PDF export for board {} and email {}", boardId, userEmail);
        String message = String.format("{\"boardId\":\"%s\", \"userEmail\":\"%s\"}", boardId, userEmail);
        rabbitTemplate.convertAndSend(EXPORT_EXCHANGE, EXPORT_ROUTING_KEY, message);
    }
}
