package com.tiendaderopa.controller;

import com.tiendaderopa.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    @Autowired
    private ChatService chatService;

    public record ChatRequest(String pregunta) {}

    @PostMapping
    public ResponseEntity<Map<String, String>> chat(@RequestBody ChatRequest req) {
        try {
            String respuesta = chatService.procesarPregunta(req.pregunta());
            return ResponseEntity.ok(Map.of("respuesta", respuesta));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(Map.of("respuesta", "Error al procesar tu pregunta: " + e.getMessage()));
        }
    }
}