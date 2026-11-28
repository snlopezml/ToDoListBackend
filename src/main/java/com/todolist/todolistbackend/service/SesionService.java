package com.todolist.todolistbackend.service;

import com.todolist.todolistbackend.model.Sesion;
import com.todolist.todolistbackend.model.Usuario;
import com.todolist.todolistbackend.repository.SesionRepository;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;

/**
 * Crea y valida sesiones. El token es un valor aleatorio imposible de adivinar
 * y vence a los 30 días.
 */
@Service
public class SesionService {

    private static final int DIAS_DE_VIGENCIA = 30;
    private static final SecureRandom aleatorio = new SecureRandom();

    private final SesionRepository repositorio;

    public SesionService(SesionRepository repositorio) {
        this.repositorio = repositorio;
    }

    /** Abre una sesión nueva y devuelve su token. */
    public String abrir(Usuario usuario) {
        byte[] bytes = new byte[32];
        aleatorio.nextBytes(bytes);
        Sesion sesion = new Sesion();
        sesion.setToken(Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
        sesion.setUsuario(usuario);
        sesion.setCreada(LocalDateTime.now());
        return repositorio.save(sesion).getToken();
    }

    /** Busca al usuario a partir del encabezado "Authorization: Bearer TOKEN". */
    public Optional<Usuario> usuarioDe(String encabezado) {
        String token = tokenDe(encabezado);
        if (token == null) {
            return Optional.empty();
        }
        return repositorio.findById(token)
                .filter(s -> s.getCreada().isAfter(LocalDateTime.now().minusDays(DIAS_DE_VIGENCIA)))
                .map(Sesion::getUsuario);
    }

    /** Cierra la sesión (el token deja de servir). */
    public void cerrar(String encabezado) {
        String token = tokenDe(encabezado);
        if (token != null) {
            repositorio.deleteById(token);
        }
    }

    private String tokenDe(String encabezado) {
        if (encabezado == null || !encabezado.startsWith("Bearer ")) {
            return null;
        }
        String token = encabezado.substring(7).trim();
        return token.isEmpty() ? null : token;
    }
}
