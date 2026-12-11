package com.example.mpaz_neb.api.mapper;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import com.example.mpaz_neb.api.dto.SolicitudResponse;
import com.example.mpaz_neb.api.model.SolicitudContrasenia;

@Mapper(componentModel = "spring")
public interface SolicitudContraseniaMapper {
    @Mapping(source = "usuario.usuario", target = "usuario")
    @Mapping(source = "usuario.contrasenia", target = "contraseniaActual")
    SolicitudResponse toResponse(SolicitudContrasenia solicitud);
    List<SolicitudResponse> toResponseList(List<SolicitudContrasenia> solicitudes);
}