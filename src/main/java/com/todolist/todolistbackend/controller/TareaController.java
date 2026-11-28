package com.todolist.todolistbackend.controller;

import com.todolist.todolistbackend.config.AutenticacionInterceptor;
import com.todolist.todolistbackend.config.ErrorApi;
import com.todolist.todolistbackend.dto.TareaDto;
import com.todolist.todolistbackend.model.Tarea;
import com.todolist.todolistbackend.model.Usuario;
import com.todolist.todolistbackend.repository.TareaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST de tareas: /api/tareas
 * Cada persona solo ve y modifica sus propias tareas.
 */
@RestController
@RequestMapping("/api/tareas")
@CrossOrigin(origins = "*")
public class TareaController {

    private final TareaRepository repositorio;

    public TareaController(TareaRepository repositorio) {
        this.repositorio = repositorio;
    }

    /** Lista las tareas del usuario. */
    @GetMapping
    public List<TareaDto> obtenerTodas(@RequestAttribute(AutenticacionInterceptor.USUARIO) Usuario yo) {
        return repositorio.findByUsuarioOrderByIdDesc(yo).stream().map(TareaDto::desde).toList();
    }

    /** Crea una tarea. El id lo genera la base de datos. */
    @PostMapping
    public TareaDto crear(@RequestAttribute(AutenticacionInterceptor.USUARIO) Usuario yo,
                          @RequestBody TareaDto datos) {
        validar(datos);
        Tarea tarea = new Tarea();
        tarea.setUsuario(yo);
        copiar(datos, tarea);
        return TareaDto.desde(repositorio.save(tarea));
    }

    /** Actualiza una tarea propia (texto, categoría o completada). */
    @PutMapping("/{id}")
    public TareaDto actualizar(@RequestAttribute(AutenticacionInterceptor.USUARIO) Usuario yo,
                               @PathVariable Long id, @RequestBody TareaDto datos) {
        Tarea tarea = propia(id, yo);
        validar(datos);
        copiar(datos, tarea);
        return TareaDto.desde(repositorio.save(tarea));
    }

    /** Elimina una tarea propia. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrar(@RequestAttribute(AutenticacionInterceptor.USUARIO) Usuario yo,
                                       @PathVariable Long id) {
        repositorio.delete(propia(id, yo));
        return ResponseEntity.noContent().build();
    }

    /** Busca la tarea solo entre las del usuario: si es de otra persona, responde 404. */
    private Tarea propia(Long id, Usuario yo) {
        return repositorio.findByIdAndUsuario(id, yo)
                .orElseThrow(() -> new ErrorApi(HttpStatus.NOT_FOUND, "La tarea no existe."));
    }

    private void validar(TareaDto datos) {
        if (datos.texto() == null || datos.texto().isBlank()) {
            throw new ErrorApi(HttpStatus.BAD_REQUEST, "La tarea no puede estar vacía.");
        }
    }

    private void copiar(TareaDto datos, Tarea tarea) {
        tarea.setTexto(datos.texto().trim());
        tarea.setCategoria(datos.categoria());
        tarea.setCompletada(datos.completada());
    }
}
