package com.example.mpaz_real_real.repository

import com.example.mpaz_real_real.data.model.SolicitudRequest
import com.example.mpaz_real_real.data.model.SolicitudResponse
import com.example.mpaz_real_real.data.remote.RetrofitInstance

open class SolicitudRepository {
    open suspend fun crearSolicitud(usuario: String, nuevaContrasenia: String): SolicitudResponse {
        return RetrofitInstance.api.crearSolicitud(SolicitudRequest(usuario, nuevaContrasenia))
    }

    open suspend fun obtenerSolicitudes(): List<SolicitudResponse> {
        return RetrofitInstance.api.obtenerSolicitudes()
    }

    open suspend fun aceptarSolicitud(id: Int): SolicitudResponse {
        return RetrofitInstance.api.aceptarSolicitud(id)
    }

    open suspend fun rechazarSolicitud(id: Int): SolicitudResponse {
        return RetrofitInstance.api.rechazarSolicitud(id)
    }
}