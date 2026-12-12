package com.example.mpaz_real_real.model

data class LoginUiState(
    val tipoUsuario: String = "",
    val usuario: String = "",
    val contrasenia: String = "",
    val usuarioSesion: String = "",
    val tipoSesion: String = "",
    val aliasSesion: String = "",
    val errores: LoginErrores = LoginErrores(),
    val ingresoCorrecto: Boolean = false,
    val recuperar: RecuperarUiState? = null,
    val solicitudEnviada: Boolean = false,
    val registro: RegistroUiState? = null,
    val cuentaSolicitada: Boolean = false,
    val perfil: PerfilUiState = PerfilUiState(),
    val administrador: AdministradorUiState = AdministradorUiState()
)