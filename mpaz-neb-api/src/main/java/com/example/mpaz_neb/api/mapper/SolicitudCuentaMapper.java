package com.example.mpaz_neb.api.mapper;

import java.util.List;
import org.mapstruct.Mapper;
import com.example.mpaz_neb.api.dto.SolicitudCuentaResponse;
import com.example.mpaz_neb.api.model.SolicitudCuenta;

@Mapper(componentModel = "spring")
public interface SolicitudCuentaMapper {
    SolicitudCuentaResponse toResponse(SolicitudCuenta solicitud);
    List<SolicitudCuentaResponse> toResponseList(List<SolicitudCuenta> solicitudes);
}