package com.example.mpaz_real_real.repository

import com.example.mpaz_real_real.data.model.LoginRequest
import com.example.mpaz_real_real.data.model.UsuarioResponse
import com.example.mpaz_real_real.data.remote.RetrofitInstance
import com.example.mpaz_real_real.data.model.PerfilRequest

open class UsuarioRepository {
    open suspend fun ingresar(usuario: String, contrasenia: String): UsuarioResponse {
        return RetrofitInstance.api.ingresar(LoginRequest(usuario, contrasenia))
    }

    open suspend fun actualizarPerfil(usuario: String, contraseniaActual: String, alias: String, contraseniaNueva: String?): UsuarioResponse {
        return RetrofitInstance.api.actualizarPerfil(usuario, PerfilRequest(contraseniaActual, alias, contraseniaNueva))
    }
}