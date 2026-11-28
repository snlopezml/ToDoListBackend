package com.todolist.todolistbackend.controller;

import com.todolist.todolistbackend.config.AutenticacionInterceptor;
import com.todolist.todolistbackend.config.ErrorApi;
import com.todolist.todolistbackend.dto.TareaDto;
import com.todolist.todolistbackend.dto.UsuarioDto;
import com.todolist.todolistbackend.model.EstadoSolicitud;
import com.todolist.todolistbackend.model.Solicitud;
import com.todolist.todolistbackend.model.Usuario;
import com.todolist.todolistbackend.repository.SolicitudRepository;
import com.todolist.todolistbackend.repository.TareaRepository;
import com.todolist.todolistbackend.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Tareas que otras personas comparten conmigo (solo lectura): /api/compartidas
 */
@RestController
@RequestMapping("/api/compartidas")
@CrossOrigin(origins = "*")
public class CompartidaController {

    private final SolicitudRepository solicitudes;
    private final UsuarioRepository usuarios;
    private final TareaRepository tareas;

    public CompartidaController(SolicitudRepository solicitudes, UsuarioRepository usuarios, TareaRepository tareas) {
        this.solicitudes = solicitudes;
        this.usuarios = usuarios;
        this.tareas = tareas;
    }

    /** Personas que aceptaron mi solicitud. */
    @GetMapping
    public List<UsuarioDto> personas(@RequestAttribute(AutenticacionInterceptor.USUARIO) Usuario yo) {
        return solicitudes.findBySolicitanteAndEstado(yo, EstadoSolicitud.ACEPTADA).stream()
                .map(Solicitud::getDestinatario)
                .map(UsuarioDto::desde)
                .toList();
    }

    /** Tareas de otra persona, solo si me dio acceso. */
    @GetMapping("/{usuarioId}/tareas")
    public List<TareaDto> tareasDe(@RequestAttribute(AutenticacionInterceptor.USUARIO) Usuario yo,
                                   @PathVariable Long usuarioId) {
        Usuario otro = usuarios.findById(usuarioId)
                .orElseThrow(() -> new ErrorApi(HttpStatus.NOT_FOUND, "El usuario no existe."));
        if (!solicitudes.existsBySolicitanteAndDestinatarioAndEstado(yo, otro, EstadoSolicitud.ACEPTADA)) {
            throw new ErrorApi(HttpStatus.FORBIDDEN, "@" + otro.getUsuario() + " no te ha dado acceso a sus tareas.");
        }
        return tareas.findByUsuarioOrderByIdDesc(otro).stream().map(TareaDto::desde).toList();
    }
}
