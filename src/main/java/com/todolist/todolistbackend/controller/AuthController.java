package com.todolist.todolistbackend.controller;

import com.todolist.todolistbackend.config.AutenticacionInterceptor;
import com.todolist.todolistbackend.config.ErrorApi;
import com.todolist.todolistbackend.dto.LoginDto;
import com.todolist.todolistbackend.dto.RegistroDto;
import com.todolist.todolistbackend.dto.SesionDto;
import com.todolist.todolistbackend.dto.UsuarioDto;
import com.todolist.todolistbackend.model.Usuario;
import com.todolist.todolistbackend.repository.UsuarioRepository;
import com.todolist.todolistbackend.service.SesionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Cuentas y sesiones: /api/auth
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UsuarioRepository usuarios;
    private final SesionService sesiones;
    private final PasswordEncoder cifrador;

    public AuthController(UsuarioRepository usuarios, SesionService sesiones, PasswordEncoder cifrador) {
        this.usuarios = usuarios;
        this.sesiones = sesiones;
        this.cifrador = cifrador;
    }

    /** Crea una cuenta y deja la sesión iniciada. */
    @PostMapping("/registro")
    public SesionDto registrar(@RequestBody RegistroDto datos) {
        String usuario = normalizar(datos.usuario());
        String nombre = datos.nombre() == null ? "" : datos.nombre().trim();

        if (!usuario.matches("[a-z0-9._]{3,20}")) {
            throw new ErrorApi(HttpStatus.BAD_REQUEST,
                    "El usuario debe tener de 3 a 20 caracteres: letras, números, punto o guion bajo.");
        }
        if (nombre.isEmpty() || nombre.length() > 60) {
            throw new ErrorApi(HttpStatus.BAD_REQUEST, "Escribe tu nombre.");
        }
        if (datos.contrasena() == null || datos.contrasena().length() < 6) {
            throw new ErrorApi(HttpStatus.BAD_REQUEST, "La contraseña debe tener al menos 6 caracteres.");
        }
        if (usuarios.existsByUsuario(usuario)) {
            throw new ErrorApi(HttpStatus.CONFLICT, "Ese usuario ya existe. Prueba con otro.");
        }

        Usuario nuevo = new Usuario();
        nuevo.setUsuario(usuario);
        nuevo.setNombre(nombre);
        nuevo.setContrasena(cifrador.encode(datos.contrasena()));
        nuevo.setCreado(LocalDateTime.now());
        nuevo = usuarios.save(nuevo);

        return new SesionDto(sesiones.abrir(nuevo), UsuarioDto.desde(nuevo));
    }

    /** Inicia sesión con usuario y contraseña. */
    @PostMapping("/login")
    public SesionDto iniciarSesion(@RequestBody LoginDto datos) {
        Usuario usuario = usuarios.findByUsuario(normalizar(datos.usuario()))
                .filter(u -> datos.contrasena() != null && cifrador.matches(datos.contrasena(), u.getContrasena()))
                .orElseThrow(() -> new ErrorApi(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos."));
        return new SesionDto(sesiones.abrir(usuario), UsuarioDto.desde(usuario));
    }

    /** Datos del usuario con sesión iniciada. */
    @GetMapping("/yo")
    public UsuarioDto yo(@RequestAttribute(AutenticacionInterceptor.USUARIO) Usuario yo) {
        return UsuarioDto.desde(yo);
    }

    /** Cierra la sesión actual. */
    @PostMapping("/salir")
    public ResponseEntity<Void> salir(@RequestHeader("Authorization") String autorizacion) {
        sesiones.cerrar(autorizacion);
        return ResponseEntity.noContent().build();
    }

    private String normalizar(String usuario) {
        return usuario == null ? "" : usuario.trim().toLowerCase(Locale.ROOT);
    }
}
