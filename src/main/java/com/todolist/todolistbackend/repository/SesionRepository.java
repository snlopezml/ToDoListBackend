package com.todolist.todolistbackend.repository;

import com.todolist.todolistbackend.model.Sesion;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla "sesiones". La llave es el token. */
public interface SesionRepository extends JpaRepository<Sesion, String> {
}
