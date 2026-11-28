package com.todolist.todolistbackend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Tarea registrada por un usuario. Cada tarea tiene un dueño.
 */
@Entity
@Table(name = "tareas")
@Data
public class Tarea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String texto;

    private String categoria;

    private boolean completada;

    /** Dueño de la tarea. Solo él puede modificarla. */
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;
}
