package com.todolist.todolistbackend.dto;

import com.todolist.todolistbackend.model.Solicitud;

/** Solicitud de acceso con los datos públicos de ambas personas. */
public record SolicitudDto(Long id, UsuarioDto solicitante, UsuarioDto destinatario, String estado, String fecha) {

    public static SolicitudDto desde(Solicitud s) {
        return new SolicitudDto(
                s.getId(),
                UsuarioDto.desde(s.getSolicitante()),
                UsuarioDto.desde(s.getDestinatario()),
                s.getEstado().name(),
                s.getFecha() == null ? null : s.getFecha().toString()
        );
    }
}
