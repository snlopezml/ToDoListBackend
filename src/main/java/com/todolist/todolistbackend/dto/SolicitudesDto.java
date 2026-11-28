package com.todolist.todolistbackend.dto;

import java.util.List;

/** Solicitudes que la persona recibió y las que envió. */
public record SolicitudesDto(List<SolicitudDto> recibidas, List<SolicitudDto> enviadas) {
}
