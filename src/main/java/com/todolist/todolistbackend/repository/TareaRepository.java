package com.todolist.todolistbackend.repository;

import com.todolist.todolistbackend.model.Tarea;
import com.todolist.todolistbackend.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a la tabla "tareas". Spring Data JPA genera las consultas a partir del nombre del método.
 */
public interface TareaRepository extends JpaRepository<Tarea, Long> {

    List<Tarea> findByUsuarioOrderByIdDesc(Usuario usuario);

    Optional<Tarea> findByIdAndUsuario(Long id, Usuario usuario);

    long countByUsuario(Usuario usuario);

    long countByUsuarioAndCompletadaTrue(Usuario usuario);
}
