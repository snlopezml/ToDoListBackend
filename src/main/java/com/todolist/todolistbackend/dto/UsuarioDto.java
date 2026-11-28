package com.todolist.todolistbackend.dto;

import com.todolist.todolistbackend.model.Usuario;

/** Datos públicos de un usuario (nunca incluye la contraseña). */
public record UsuarioDto(Long id, String usuario, String nombre, String foto) {

    public static UsuarioDto desde(Usuario usuario) {
        return new UsuarioDto(usuario.getId(), usuario.getUsuario(), usuario.getNombre(), usuario.getFoto());
    }
}
