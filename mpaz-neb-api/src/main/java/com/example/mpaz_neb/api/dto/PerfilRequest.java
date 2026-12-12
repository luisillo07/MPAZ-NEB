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
public class PerfilRequest {

    @Schema(description = "Contraseña que tiene hoy la cuenta", example = "1234")
    @NotBlank
    private String contraseniaActual;

    @Schema(description = "Nombre que se muestra en la app", example = "Profe Ana")
    @NotBlank
    @Length(max = 50)
    private String alias;

    @Schema(description = "Contraseña nueva; si no se envía, se mantiene la actual", example = "Sol.33")
    @Length(min = 4, max = 30)
    private String contraseniaNueva;
}