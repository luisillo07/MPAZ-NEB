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
public class SolicitudRequest {

    @Schema(description = "Cuenta que pide el cambio", example = "estudiante3")
    @NotBlank
    private String usuario;

    @Schema(description = "Nueva contraseña que espera la aprobación del administrador", example = "Sol.33")
    @NotBlank
    @Length(min = 4, max = 30)
    private String contraseniaSolicitada;
}