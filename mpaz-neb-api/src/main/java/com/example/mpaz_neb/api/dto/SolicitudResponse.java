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
public class SolicitudResponse {

    @Schema(description = "ID de la solicitud")
    private Integer id;

    @Schema(description = "Cuenta que pide el cambio", example = "estudiante3")
    private String usuario;

    @Schema(description = "Contraseña que tiene hoy la cuenta", example = "1234.3")
    private String contraseniaActual;

    @Schema(description = "Contraseña nueva que se pidió", example = "Sol.33")
    private String contraseniaSolicitada;

    @Schema(description = "pendiente, aceptada o rechazada", example = "pendiente")
    private String estado;

    @Schema(description = "Cuándo se pidió")
    private LocalDateTime fecha;
}