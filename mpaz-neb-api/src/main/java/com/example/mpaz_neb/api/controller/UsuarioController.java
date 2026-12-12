package com.example.mpaz_neb.api.controller;

import com.example.mpaz_neb.api.dto.ApiErrorResponse;
import com.example.mpaz_neb.api.dto.LoginRequest;
import com.example.mpaz_neb.api.dto.UsuarioResponse;
import com.example.mpaz_neb.api.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.mpaz_neb.api.dto.PerfilRequest;

@RestController
@RequestMapping("/api/usuario")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Ingreso y perfil de las cuentas de los cuatro perfiles")
public class UsuarioController {
    private final UsuarioService usuarioService;

    @Operation(summary = "Ingresar con usuario y contraseña")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Ingreso correcto"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos no válidos",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuario o contraseña incorrectos",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "La cuenta espera la aprobación del administrador",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Error interno del servidor",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            )
    })
    @PostMapping("/login")
    public ResponseEntity<UsuarioResponse> ingresar(@Valid @RequestBody LoginRequest loginRequest) {
        UsuarioResponse usuario = usuarioService.ingresar(loginRequest);
        return ResponseEntity.ok(usuario);
    }

    @Operation(summary = "Cambiar el alias y, si se pide, la contraseña")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Perfil actualizado"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos no válidos",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuario no encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "La contraseña actual no es correcta",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Error interno del servidor",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            )
    })
    @PutMapping("/{usuario}/perfil")
    public ResponseEntity<UsuarioResponse> actualizarPerfil(@PathVariable String usuario, @Valid @RequestBody PerfilRequest perfilRequest) {
        UsuarioResponse respuesta = usuarioService.actualizarPerfil(usuario, perfilRequest);
        return ResponseEntity.ok(respuesta);
    }
}