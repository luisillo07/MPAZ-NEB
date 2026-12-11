package com.example.mpaz_neb.api.service;

import java.util.List;
import com.example.mpaz_neb.api.dto.SolicitudRequest;
import com.example.mpaz_neb.api.dto.SolicitudResponse;

public interface SolicitudContraseniaService {
    public SolicitudResponse crearSolicitud(SolicitudRequest solicitudRequest);
    public List<SolicitudResponse> obtenerPendientes();
    public SolicitudResponse aceptarSolicitud(Integer id);
    public SolicitudResponse rechazarSolicitud(Integer id);
}