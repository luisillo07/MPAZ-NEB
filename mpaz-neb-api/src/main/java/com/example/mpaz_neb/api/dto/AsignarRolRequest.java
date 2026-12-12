package com.example.mpaz_neb.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class AsignarRolRequest {

    @Schema(description = "estudiante, docente o asistente", example = "estudiante")
    @NotBlank
    private String tipoUsuario;
}