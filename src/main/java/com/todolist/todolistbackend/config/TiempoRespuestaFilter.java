package com.todolist.todolistbackend.config;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Registra cuánto tarda el servidor en responder cada petición a /api/tareas.
 * Formato en consola: TIEMPOS : METODO;RUTA;ESTADO;MILISEGUNDOS
 * Estos datos se usan para medir el tiempo de respuesta en la investigación.
 */
@Component
public class TiempoRespuestaFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger("TIEMPOS");

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        long inicio = System.nanoTime();
        chain.doFilter(req, res);
        long ms = (System.nanoTime() - inicio) / 1_000_000;

        HttpServletRequest peticion = (HttpServletRequest) req;
        if (peticion.getRequestURI().startsWith("/api/tareas")) {
            int estado = ((HttpServletResponse) res).getStatus();
            log.info("{};{};{};{}", peticion.getMethod(), peticion.getRequestURI(), estado, ms);
        }
    }
}
