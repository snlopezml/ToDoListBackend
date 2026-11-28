package com.todolist.todolistbackend.dto;

/**
 * Perfil del usuario con sesión iniciada: datos y un pequeño resumen.
 * compartesCon = personas que pueden ver mis tareas; vesA = personas cuyas tareas puedo ver.
 */
public record PerfilDto(
        Long id,
        String usuario,
        String nombre,
        String foto,
        String creado,
        String tema,
        long tareas,
        long completadas,
        long compartesCon,
        long vesA
) {
}
