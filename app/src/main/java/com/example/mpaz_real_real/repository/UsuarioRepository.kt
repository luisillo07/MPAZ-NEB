package com.example.mpaz_real_real.repository

import com.example.mpaz_real_real.data.model.LoginRequest
import com.example.mpaz_real_real.data.model.UsuarioResponse
import com.example.mpaz_real_real.data.remote.RetrofitInstance

open class UsuarioRepository {
    open suspend fun ingresar(usuario: String, contrasenia: String): UsuarioResponse {
        return RetrofitInstance.api.ingresar(LoginRequest(usuario, contrasenia))
    }
}