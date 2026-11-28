package com.todolist.todolistbackend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Sesión iniciada. La app envía el token en cada petición:
 * Authorization: Bearer TOKEN
 */
@Entity
@Table(name = "sesiones")
@Data
public class Sesion {

    @Id
    private String token;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    private LocalDateTime creada;
}
