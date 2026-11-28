package com.todolist.todolistbackend.dto;

import com.todolist.todolistbackend.model.Tarea;

/** Tarea tal como viaja entre la app y el servidor (sin datos del dueño). */
public record TareaDto(Long id, String texto, String categoria, boolean completada) {

    public static TareaDto desde(Tarea tarea) {
        return new TareaDto(tarea.getId(), tarea.getTexto(), tarea.getCategoria(), tarea.isCompletada());
    }
}
