package com.example.mpaz_neb.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SolicitudCuentaResponse {

    @Schema(description = "ID de la solicitud")
    private Integer id;

    @Schema(description = "Usuario que se pidió", example = "profe.ana")
    private String usuario;

    @Schema(description = "Nombre que se muestra en la app", example = "Anita")
    private String alias;

    @Schema(description = "Nombre; solo si es estudiante", example = "Ana Pérez")
    private String nombre;

    @Schema(description = "Curso; solo si es estudiante", example = "2.º básico")
    private String curso;

    @Schema(description = "Rol que dio el administrador al aceptar", example = "estudiante")
    private String tipoUsuario;

    @Schema(description = "Código de la ficha creada si el rol es estudiante", example = "EST-007")
    private String codigoEstudiante;

    @Schema(description = "pendiente o aceptada", example = "pendiente")
    private String estado;

    @Schema(description = "Cuándo se pidió")
    private LocalDateTime fecha;
}