package com.todolist.todolistbackend.controller;

import com.todolist.todolistbackend.model.Tarea;
import com.todolist.todolistbackend.repository.TareaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST de tareas: /api/tareas
 */
@RestController
@RequestMapping("/api/tareas")
@CrossOrigin(origins = "*")
public class TareaController {

    private final TareaRepository repositorio;

    public TareaController(TareaRepository repositorio) {
        this.repositorio = repositorio;
    }

    /** Lista todas las tareas. */
    @GetMapping
    public List<Tarea> obtenerTodas() {
        return repositorio.findAll();
    }

    /** Crea una tarea. El id lo genera la base de datos. */
    @PostMapping
    public ResponseEntity<Tarea> crear(@RequestBody Tarea tarea) {
        if (textoVacio(tarea)) {
            return ResponseEntity.badRequest().build();
        }
        tarea.setId(null);
        return ResponseEntity.ok(repositorio.save(tarea));
    }

    /** Actualiza una tarea existente (por ejemplo, al marcarla como completada). */
    @PutMapping("/{id}")
    public ResponseEntity<Tarea> actualizar(@PathVariable Long id, @RequestBody Tarea tarea) {
        if (!repositorio.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        if (textoVacio(tarea)) {
            return ResponseEntity.badRequest().build();
        }
        tarea.setId(id);
        return ResponseEntity.ok(repositorio.save(tarea));
    }

    /** Elimina una tarea. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrar(@PathVariable Long id) {
        if (!repositorio.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repositorio.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private boolean textoVacio(Tarea tarea) {
        return tarea.getTexto() == null || tarea.getTexto().isBlank();
    }
}
