package com.example.mpaz_neb.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class LoginRequest {

    @Schema(description = "Usuario", example = "docente")
    @NotBlank
    private String usuario;

    @Schema(description = "Contraseña", example = "1234")
    @NotBlank
    private String contrasenia;
}