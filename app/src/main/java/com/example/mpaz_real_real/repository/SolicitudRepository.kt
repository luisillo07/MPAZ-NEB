package com.example.mpaz_real_real.repository

import com.example.mpaz_real_real.data.model.SolicitudRequest
import com.example.mpaz_real_real.data.model.SolicitudResponse
import com.example.mpaz_real_real.data.remote.RetrofitInstance
import com.example.mpaz_real_real.data.model.SolicitudCuentaRequest
import com.example.mpaz_real_real.data.model.SolicitudCuentaResponse
import com.example.mpaz_real_real.data.model.AsignarRolRequest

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

    open suspend fun crearCuenta(usuario: String, contrasenia: String, alias: String, nombre: String?, curso: String?): SolicitudCuentaResponse {
        return RetrofitInstance.api.crearCuenta(SolicitudCuentaRequest(usuario, contrasenia, alias, nombre, curso))
    }

    open suspend fun obtenerCuentas(): List<SolicitudCuentaResponse> {
        return RetrofitInstance.api.obtenerCuentas()
    }

    open suspend fun aceptarCuenta(id: Int, tipoUsuario: String): SolicitudCuentaResponse {
        return RetrofitInstance.api.aceptarCuenta(id, AsignarRolRequest(tipoUsuario))
    }

    open suspend fun rechazarCuenta(id: Int) {
        RetrofitInstance.api.rechazarCuenta(id)
    }
}