package com.example.backend.model;

import jakarta.validation.constraints.NotBlank;

/** Cuerpo de la peticion de login: { "usuario": "admin", "clave": "Admin1234" } */
public record LoginRequest(
        @NotBlank String usuario,
        @NotBlank String clave
) {}
