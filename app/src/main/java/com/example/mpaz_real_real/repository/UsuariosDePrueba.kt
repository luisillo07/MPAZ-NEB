package com.example.mpaz_real_real.repository

import com.example.mpaz_real_real.data.local.entity.UsuarioEntity

val usuariosDePrueba = listOf(
    UsuarioEntity(usuario = "administrador", contrasenia = "1234", tipoUsuario = "administrador"),
    UsuarioEntity(usuario = "docente", contrasenia = "1234", tipoUsuario = "docente"),
    UsuarioEntity(usuario = "asistente1", contrasenia = "1234.1", tipoUsuario = "asistente"),
    UsuarioEntity(usuario = "asistente2", contrasenia = "1234.2", tipoUsuario = "asistente"),
    UsuarioEntity(usuario = "estudiante1", contrasenia = "1234.1", tipoUsuario = "estudiante"),
    UsuarioEntity(usuario = "estudiante2", contrasenia = "1234.2", tipoUsuario = "estudiante"),
    UsuarioEntity(usuario = "estudiante3", contrasenia = "1234.3", tipoUsuario = "estudiante"),
    UsuarioEntity(usuario = "estudiante4", contrasenia = "1234.4", tipoUsuario = "estudiante"),
    UsuarioEntity(usuario = "estudiante5", contrasenia = "1234.5", tipoUsuario = "estudiante"),
    UsuarioEntity(usuario = "estudiante6", contrasenia = "1234.6", tipoUsuario = "estudiante")
)