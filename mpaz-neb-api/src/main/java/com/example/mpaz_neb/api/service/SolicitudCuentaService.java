package com.example.mpaz_neb.api.service;

import java.util.List;
import com.example.mpaz_neb.api.dto.AsignarRolRequest;
import com.example.mpaz_neb.api.dto.SolicitudCuentaRequest;
import com.example.mpaz_neb.api.dto.SolicitudCuentaResponse;

public interface SolicitudCuentaService {
    public SolicitudCuentaResponse crearSolicitud(SolicitudCuentaRequest solicitudRequest);
    public List<SolicitudCuentaResponse> obtenerPendientes();
    public SolicitudCuentaResponse aceptarSolicitud(Integer id, AsignarRolRequest rolRequest);
    public void rechazarSolicitud(Integer id);
}