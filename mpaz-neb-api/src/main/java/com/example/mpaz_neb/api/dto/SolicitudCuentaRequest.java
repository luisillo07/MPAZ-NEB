package com.example.mpaz_neb.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.validator.constraints.Length;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class SolicitudCuentaRequest {

    @Schema(description = "Usuario con el que entrará a la app", example = "profe.ana")
    @NotBlank
    @Length(min = 4, max = 50)
    private String usuario;

    @Schema(description = "Contraseña de la cuenta", example = "Sol.33")
    @NotBlank
    @Length(min = 4, max = 30)
    private String contrasenia;

    @Schema(description = "Nombre que se muestra en la app", example = "Profe Ana")
    @NotBlank
    @Length(max = 50)
    private String alias;

    @Schema(description = "Nombre; solo si es estudiante", example = "Ana Pérez")
    @Length(max = 150)
    private String nombre;

    @Schema(description = "Curso; solo si es estudiante", example = "2.º básico")
    @Length(max = 20)
    private String curso;
}