package com.todolist.todolistbackend.repository;

import com.todolist.todolistbackend.model.EstadoSolicitud;
import com.todolist.todolistbackend.model.Solicitud;
import com.todolist.todolistbackend.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Acceso a la tabla "solicitudes". */
public interface SolicitudRepository extends JpaRepository<Solicitud, Long> {

    List<Solicitud> findByDestinatarioOrderByFechaDesc(Usuario destinatario);

    List<Solicitud> findBySolicitanteOrderByFechaDesc(Usuario solicitante);

    List<Solicitud> findBySolicitanteAndEstado(Usuario solicitante, EstadoSolicitud estado);

    Optional<Solicitud> findBySolicitanteAndDestinatario(Usuario solicitante, Usuario destinatario);

    long countByDestinatarioAndEstado(Usuario destinatario, EstadoSolicitud estado);

    long countBySolicitanteAndEstado(Usuario solicitante, EstadoSolicitud estado);

    boolean existsBySolicitanteAndDestinatarioAndEstado(Usuario solicitante, Usuario destinatario, EstadoSolicitud estado);
}
