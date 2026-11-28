package com.todolist.todolistbackend.repository;

import com.todolist.todolistbackend.model.Tarea;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a la tabla "tareas". Spring Data JPA genera las consultas básicas.
 */
public interface TareaRepository extends JpaRepository<Tarea, Long> {
}
