package com.example.mpaz_neb.api.controller;

import com.example.mpaz_neb.api.dto.ApiErrorResponse;
import com.example.mpaz_neb.api.dto.SolicitudRequest;
import com.example.mpaz_neb.api.dto.SolicitudResponse;
import com.example.mpaz_neb.api.service.SolicitudContraseniaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/solicitud")
@RequiredArgsConstructor
@Tag(name = "Solicitudes de contraseña", description = "Cambios de contraseña que aprueba o rechaza el administrador")
public class SolicitudContraseniaController {
    private final SolicitudContraseniaService solicitudService;

    @Operation(summary = "Pedir una nueva contraseña")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Solicitud guardada como pendiente"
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
                    responseCode = "500",
                    description = "Error interno del servidor",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            )
    })
    @PostMapping
    public ResponseEntity<SolicitudResponse> crearSolicitud(@Valid @RequestBody SolicitudRequest solicitudRequest) {
        SolicitudResponse solicitud = solicitudService.crearSolicitud(solicitudRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(solicitud);
    }

    @Operation(summary = "Listar las solicitudes pendientes")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista entregada"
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
    @GetMapping
    public ResponseEntity<List<SolicitudResponse>> obtenerPendientes() {
        List<SolicitudResponse> solicitudes = solicitudService.obtenerPendientes();
        return ResponseEntity.ok(solicitudes);
    }

    @Operation(summary = "Aceptar una solicitud: la contraseña nueva reemplaza a la actual")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Solicitud aceptada"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Solicitud no encontrada",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "La solicitud ya no está pendiente",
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
    @PutMapping("/{id}/aceptar")
    public ResponseEntity<SolicitudResponse> aceptarSolicitud(@PathVariable Integer id) {
        SolicitudResponse solicitud = solicitudService.aceptarSolicitud(id);
        return ResponseEntity.ok(solicitud);
    }

    @Operation(summary = "Rechazar una solicitud: la contraseña actual se mantiene")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Solicitud rechazada"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Solicitud no encontrada",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "La solicitud ya no está pendiente",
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
    @PutMapping("/{id}/rechazar")
    public ResponseEntity<SolicitudResponse> rechazarSolicitud(@PathVariable Integer id) {
        SolicitudResponse solicitud = solicitudService.rechazarSolicitud(id);
        return ResponseEntity.ok(solicitud);
    }
}