package com.todolist.todolistbackend.dto;

/** Respuesta al registrarse o iniciar sesión: el token y los datos del usuario. */
public record SesionDto(String token, UsuarioDto usuario) {
}
