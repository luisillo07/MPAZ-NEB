package com.example.mpaz_neb.api.controller;

import com.example.mpaz_neb.api.dto.ApiErrorResponse;
import com.example.mpaz_neb.api.dto.AsignarRolRequest;
import com.example.mpaz_neb.api.dto.SolicitudCuentaRequest;
import com.example.mpaz_neb.api.dto.SolicitudCuentaResponse;
import com.example.mpaz_neb.api.service.SolicitudCuentaService;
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
@RequestMapping("/api/cuenta")
@RequiredArgsConstructor
@Tag(name = "Solicitudes de cuenta", description = "Cuentas nuevas que el administrador acepta con un rol o rechaza")
public class SolicitudCuentaController {
    private final SolicitudCuentaService solicitudService;

    @Operation(summary = "Pedir una cuenta nueva")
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
                    responseCode = "409",
                    description = "Ese usuario ya existe",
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
    public ResponseEntity<SolicitudCuentaResponse> crearSolicitud(@Valid @RequestBody SolicitudCuentaRequest solicitudRequest) {
        SolicitudCuentaResponse solicitud = solicitudService.crearSolicitud(solicitudRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(solicitud);
    }

    @Operation(summary = "Listar las solicitudes de cuenta pendientes")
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
    public ResponseEntity<List<SolicitudCuentaResponse>> obtenerPendientes() {
        List<SolicitudCuentaResponse> solicitudes = solicitudService.obtenerPendientes();
        return ResponseEntity.ok(solicitudes);
    }

    @Operation(summary = "Aceptar una solicitud: se crea la cuenta con el rol elegido")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Solicitud aceptada"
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
                    description = "Solicitud no encontrada",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "La solicitud ya no está pendiente, el rol no se puede asignar o faltan el nombre o el curso",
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
    public ResponseEntity<SolicitudCuentaResponse> aceptarSolicitud(@PathVariable Integer id, @Valid @RequestBody AsignarRolRequest rolRequest) {
        SolicitudCuentaResponse solicitud = solicitudService.aceptarSolicitud(id, rolRequest);
        return ResponseEntity.ok(solicitud);
    }

    @Operation(summary = "Rechazar una solicitud: se borra y no se crea la cuenta")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Solicitud rechazada y borrada",
                    content = @Content(mediaType = "application/json")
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
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> rechazarSolicitud(@PathVariable Integer id) {
        solicitudService.rechazarSolicitud(id);
        return ResponseEntity.noContent().build();
    }
}