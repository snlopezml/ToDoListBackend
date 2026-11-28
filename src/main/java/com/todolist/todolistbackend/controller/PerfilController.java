package com.todolist.todolistbackend.controller;

import com.todolist.todolistbackend.config.AutenticacionInterceptor;
import com.todolist.todolistbackend.config.ErrorApi;
import com.todolist.todolistbackend.dto.CambioContrasenaDto;
import com.todolist.todolistbackend.dto.FotoDto;
import com.todolist.todolistbackend.dto.NombreDto;
import com.todolist.todolistbackend.dto.PerfilDto;
import com.todolist.todolistbackend.dto.TemaDto;
import com.todolist.todolistbackend.dto.UsuarioDto;
import com.todolist.todolistbackend.model.EstadoSolicitud;
import com.todolist.todolistbackend.model.Usuario;
import com.todolist.todolistbackend.repository.SolicitudRepository;
import com.todolist.todolistbackend.repository.TareaRepository;
import com.todolist.todolistbackend.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;

/**
 * Perfil del usuario: /api/perfil
 */
@RestController
@RequestMapping("/api/perfil")
@CrossOrigin(origins = "*")
public class PerfilController {

    /** Tamaño máximo de la foto ya codificada (~300 KB). La app la reduce a 320x320. */
    private static final int MAX_FOTO = 400_000;

    private final UsuarioRepository usuarios;
    private final TareaRepository tareas;
    private final SolicitudRepository solicitudes;
    private final PasswordEncoder cifrador;

    public PerfilController(UsuarioRepository usuarios, TareaRepository tareas,
                            SolicitudRepository solicitudes, PasswordEncoder cifrador) {
        this.usuarios = usuarios;
        this.tareas = tareas;
        this.solicitudes = solicitudes;
        this.cifrador = cifrador;
    }

    /** Mi perfil con un resumen de tareas y personas con las que comparto. */
    @GetMapping
    public PerfilDto ver(@RequestAttribute(AutenticacionInterceptor.USUARIO) Usuario yo) {
        Usuario u = actual(yo);
        return new PerfilDto(
                u.getId(),
                u.getUsuario(),
                u.getNombre(),
                u.getFoto(),
                u.getCreado() == null ? null : u.getCreado().toString(),
                u.getTema() == null ? "SISTEMA" : u.getTema(),
                tareas.countByUsuario(u),
                tareas.countByUsuarioAndCompletadaTrue(u),
                solicitudes.countByDestinatarioAndEstado(u, EstadoSolicitud.ACEPTADA),
                solicitudes.countBySolicitanteAndEstado(u, EstadoSolicitud.ACEPTADA)
        );
    }

    /** Cambia el nombre para mostrar. */
    @PutMapping
    public UsuarioDto cambiarNombre(@RequestAttribute(AutenticacionInterceptor.USUARIO) Usuario yo,
                                    @RequestBody NombreDto datos) {
        String nombre = datos.nombre() == null ? "" : datos.nombre().trim();
        if (nombre.isEmpty() || nombre.length() > 60) {
            throw new ErrorApi(HttpStatus.BAD_REQUEST, "Escribe un nombre de 1 a 60 caracteres.");
        }
        Usuario u = actual(yo);
        u.setNombre(nombre);
        return UsuarioDto.desde(usuarios.save(u));
    }

    /** Sube o reemplaza la foto de perfil. */
    @PutMapping("/foto")
    public UsuarioDto subirFoto(@RequestAttribute(AutenticacionInterceptor.USUARIO) Usuario yo,
                                @RequestBody FotoDto datos) {
        String foto = datos.foto() == null ? "" : datos.foto().trim();
        if (foto.isEmpty() || foto.length() > MAX_FOTO) {
            throw new ErrorApi(HttpStatus.BAD_REQUEST, "La foto está vacía o es demasiado grande.");
        }
        try {
            Base64.getDecoder().decode(foto);
        } catch (IllegalArgumentException e) {
            throw new ErrorApi(HttpStatus.BAD_REQUEST, "La foto no tiene un formato válido.");
        }
        Usuario u = actual(yo);
        u.setFoto(foto);
        return UsuarioDto.desde(usuarios.save(u));
    }

    /** Quita la foto de perfil. */
    @DeleteMapping("/foto")
    public UsuarioDto quitarFoto(@RequestAttribute(AutenticacionInterceptor.USUARIO) Usuario yo) {
        Usuario u = actual(yo);
        u.setFoto(null);
        return UsuarioDto.desde(usuarios.save(u));
    }

    /** Guarda el tema preferido de la cuenta. */
    @PutMapping("/tema")
    public ResponseEntity<Void> cambiarTema(@RequestAttribute(AutenticacionInterceptor.USUARIO) Usuario yo,
                                            @RequestBody TemaDto datos) {
        String tema = datos.tema() == null ? "" : datos.tema().trim().toUpperCase();
        if (!java.util.List.of("SISTEMA", "CLARO", "OSCURO").contains(tema)) {
            throw new ErrorApi(HttpStatus.BAD_REQUEST, "El tema debe ser SISTEMA, CLARO u OSCURO.");
        }
        Usuario u = actual(yo);
        u.setTema(tema);
        usuarios.save(u);
        return ResponseEntity.noContent().build();
    }

    /** Cambia la contraseña. Hay que escribir la actual para confirmar que eres tú. */
    @PutMapping("/contrasena")
    public ResponseEntity<Void> cambiarContrasena(@RequestAttribute(AutenticacionInterceptor.USUARIO) Usuario yo,
                                                  @RequestBody CambioContrasenaDto datos) {
        Usuario u = actual(yo);
        if (datos.actual() == null || !cifrador.matches(datos.actual(), u.getContrasena())) {
            throw new ErrorApi(HttpStatus.BAD_REQUEST, "La contraseña actual no es correcta.");
        }
        if (datos.nueva() == null || datos.nueva().length() < 6) {
            throw new ErrorApi(HttpStatus.BAD_REQUEST, "La nueva contraseña debe tener al menos 6 caracteres.");
        }
        u.setContrasena(cifrador.encode(datos.nueva()));
        usuarios.save(u);
        return ResponseEntity.noContent().build();
    }

    /** Versión más reciente del usuario desde la base de datos. */
    private Usuario actual(Usuario yo) {
        return usuarios.findById(yo.getId())
                .orElseThrow(() -> new ErrorApi(HttpStatus.UNAUTHORIZED, "Inicia sesión para continuar."));
    }
}
