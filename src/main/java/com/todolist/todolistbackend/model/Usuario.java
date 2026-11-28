package com.todolist.todolistbackend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Persona registrada en la app. La contraseña se guarda cifrada (BCrypt), nunca en texto plano.
 */
@Entity
@Table(name = "usuarios")
@Data
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nombre de usuario único, en minúsculas (por ejemplo "jennifer"). */
    @Column(nullable = false, unique = true, length = 20)
    private String usuario;

    /** Nombre para mostrar (por ejemplo "Jennifer Martínez"). */
    @Column(nullable = false, length = 60)
    private String nombre;

    /** Contraseña cifrada con BCrypt. */
    @Column(nullable = false)
    private String contrasena;

    /** Foto de perfil en JPEG codificado en Base64 (pequeña, la app la reduce antes de subirla). */
    @Column(columnDefinition = "TEXT")
    private String foto;

    /** Fecha de registro. */
    private LocalDateTime creado;
}
