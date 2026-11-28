package com.todolist.todolistbackend.config;

import com.todolist.todolistbackend.model.Usuario;
import com.todolist.todolistbackend.service.SesionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * Revisa el token de cada petición. Si es válido, deja al usuario en la petición
 * para que los controladores sepan quién está usando la app.
 */
@Component
public class AutenticacionInterceptor implements HandlerInterceptor {

    /** Nombre del atributo con el usuario actual (se lee con @RequestAttribute). */
    public static final String USUARIO = "usuarioActual";

    private final SesionService sesiones;

    public AutenticacionInterceptor(SesionService sesiones) {
        this.sesiones = sesiones;
    }

    @Override
    public boolean preHandle(HttpServletRequest peticion, HttpServletResponse respuesta, Object handler)
            throws Exception {
        if ("OPTIONS".equalsIgnoreCase(peticion.getMethod())) {
            return true; // Consultas previas del navegador (CORS)
        }
        Optional<Usuario> usuario = sesiones.usuarioDe(peticion.getHeader("Authorization"));
        if (usuario.isEmpty()) {
            respuesta.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            respuesta.setContentType("application/json");
            respuesta.setCharacterEncoding(StandardCharsets.UTF_8.name());
            respuesta.getWriter().write("{\"mensaje\":\"Inicia sesión para continuar.\"}");
            return false;
        }
        peticion.setAttribute(USUARIO, usuario.get());
        return true;
    }
}
