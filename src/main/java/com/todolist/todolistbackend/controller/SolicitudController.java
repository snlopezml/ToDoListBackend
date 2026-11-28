package com.todolist.todolistbackend.controller;

import com.todolist.todolistbackend.config.AutenticacionInterceptor;
import com.todolist.todolistbackend.config.ErrorApi;
import com.todolist.todolistbackend.dto.NuevaSolicitudDto;
import com.todolist.todolistbackend.dto.SolicitudDto;
import com.todolist.todolistbackend.dto.SolicitudesDto;
import com.todolist.todolistbackend.model.EstadoSolicitud;
import com.todolist.todolistbackend.model.Solicitud;
import com.todolist.todolistbackend.model.Usuario;
import com.todolist.todolistbackend.repository.SolicitudRepository;
import com.todolist.todolistbackend.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;

/**
 * Solicitudes para ver las tareas de otra persona: /api/solicitudes
 */
@RestController
@RequestMapping("/api/solicitudes")
@CrossOrigin(origins = "*")
public class SolicitudController {

    private final SolicitudRepository solicitudes;
    private final UsuarioRepository usuarios;

    public SolicitudController(SolicitudRepository solicitudes, UsuarioRepository usuarios) {
        this.solicitudes = solicitudes;
        this.usuarios = usuarios;
    }

    /** Solicitudes recibidas y enviadas por el usuario. */
    @GetMapping
    public SolicitudesDto listar(@RequestAttribute(AutenticacionInterceptor.USUARIO) Usuario yo) {
        return new SolicitudesDto(
                solicitudes.findByDestinatarioOrderByFechaDesc(yo).stream().map(SolicitudDto::desde).toList(),
                solicitudes.findBySolicitanteOrderByFechaDesc(yo).stream().map(SolicitudDto::desde).toList()
        );
    }

    /** Pide acceso a las tareas de otra persona (por su nombre de usuario). */
    @PostMapping
    public SolicitudDto enviar(@RequestAttribute(AutenticacionInterceptor.USUARIO) Usuario yo,
                               @RequestBody NuevaSolicitudDto datos) {
        String nombreUsuario = datos.usuario() == null ? "" : datos.usuario().trim().replace("@", "").toLowerCase(Locale.ROOT);
        Usuario otro = usuarios.findByUsuario(nombreUsuario)
                .orElseThrow(() -> new ErrorApi(HttpStatus.NOT_FOUND, "No existe el usuario @" + nombreUsuario + "."));
        if (Objects.equals(otro.getId(), yo.getId())) {
            throw new ErrorApi(HttpStatus.BAD_REQUEST, "No puedes enviarte una solicitud a ti misma/o.");
        }

        Solicitud solicitud = solicitudes.findBySolicitanteAndDestinatario(yo, otro).orElse(null);
        if (solicitud != null && solicitud.getEstado() == EstadoSolicitud.ACEPTADA) {
            throw new ErrorApi(HttpStatus.CONFLICT, "Ya tienes acceso a las tareas de @" + otro.getUsuario() + ".");
        }
        if (solicitud != null && solicitud.getEstado() == EstadoSolicitud.PENDIENTE) {
            throw new ErrorApi(HttpStatus.CONFLICT, "Ya le enviaste una solicitud a @" + otro.getUsuario() + ".");
        }
        if (solicitud == null) {
            solicitud = new Solicitud();
            solicitud.setSolicitante(yo);
            solicitud.setDestinatario(otro);
        }
        // Si antes fue rechazada, se vuelve a enviar.
        solicitud.setEstado(EstadoSolicitud.PENDIENTE);
        solicitud.setFecha(LocalDateTime.now());
        return SolicitudDto.desde(solicitudes.save(solicitud));
    }

    /** El destinatario acepta: el solicitante podrá ver sus tareas. */
    @PutMapping("/{id}/aceptar")
    public SolicitudDto aceptar(@RequestAttribute(AutenticacionInterceptor.USUARIO) Usuario yo,
                                @PathVariable Long id) {
        return responder(yo, id, EstadoSolicitud.ACEPTADA);
    }

    /** El destinatario rechaza la solicitud. */
    @PutMapping("/{id}/rechazar")
    public SolicitudDto rechazar(@RequestAttribute(AutenticacionInterceptor.USUARIO) Usuario yo,
                                 @PathVariable Long id) {
        return responder(yo, id, EstadoSolicitud.RECHAZADA);
    }

    /**
     * Borra la solicitud. Sirve para:
     * - el solicitante: cancelar su solicitud o dejar de ver las tareas;
     * - el destinatario: quitarle el acceso a esa persona.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> quitar(@RequestAttribute(AutenticacionInterceptor.USUARIO) Usuario yo,
                                       @PathVariable Long id) {
        Solicitud solicitud = buscar(id);
        boolean participa = Objects.equals(solicitud.getSolicitante().getId(), yo.getId())
                || Objects.equals(solicitud.getDestinatario().getId(), yo.getId());
        if (!participa) {
            throw new ErrorApi(HttpStatus.NOT_FOUND, "La solicitud no existe.");
        }
        solicitudes.delete(solicitud);
        return ResponseEntity.noContent().build();
    }

    private SolicitudDto responder(Usuario yo, Long id, EstadoSolicitud nuevoEstado) {
        Solicitud solicitud = buscar(id);
        if (!Objects.equals(solicitud.getDestinatario().getId(), yo.getId())) {
            throw new ErrorApi(HttpStatus.NOT_FOUND, "La solicitud no existe.");
        }
        if (solicitud.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw new ErrorApi(HttpStatus.CONFLICT, "Esta solicitud ya fue respondida.");
        }
        solicitud.setEstado(nuevoEstado);
        return SolicitudDto.desde(solicitudes.save(solicitud));
    }

    private Solicitud buscar(Long id) {
        return solicitudes.findById(id)
                .orElseThrow(() -> new ErrorApi(HttpStatus.NOT_FOUND, "La solicitud no existe."));
    }
}
