package com.todolist.todolistbackend.config;

import org.springframework.http.HttpStatus;

/**
 * Error con código HTTP y un mensaje claro para mostrar en la app.
 * Ejemplo: throw new ErrorApi(HttpStatus.NOT_FOUND, "No existe el usuario");
 */
public class ErrorApi extends RuntimeException {

    private final HttpStatus estado;

    public ErrorApi(HttpStatus estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }

    public HttpStatus getEstado() {
        return estado;
    }
}
