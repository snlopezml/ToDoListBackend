package com.todolist.todolistbackend.dto;

/** Para cambiar la contraseña hay que escribir la actual. */
public record CambioContrasenaDto(String actual, String nueva) {
}
