package com.todolist.todolistbackend.config;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/** Convierte un ErrorApi en una respuesta JSON: { "mensaje": "..." } */
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(ErrorApi.class)
    public ResponseEntity<Map<String, String>> manejar(ErrorApi error) {
        return ResponseEntity.status(error.getEstado()).body(Map.of("mensaje", error.getMessage()));
    }
}
