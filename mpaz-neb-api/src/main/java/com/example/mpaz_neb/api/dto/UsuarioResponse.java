package com.example.mpaz_neb.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UsuarioResponse {

    @Schema(description = "Cuenta con la que entra a la app", example = "estudiante1")
    private String usuario;

    @Schema(description = "docente, asistente, estudiante o administrador", example = "estudiante")
    private String tipoUsuario;

    @Schema(description = "Nombre que se muestra en la app", example = "Profe Ana")
    private String alias;
}