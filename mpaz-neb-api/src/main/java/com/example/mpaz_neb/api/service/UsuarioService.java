package com.example.mpaz_neb.api.service;

import com.example.mpaz_neb.api.dto.LoginRequest;
import com.example.mpaz_neb.api.dto.UsuarioResponse;
import com.example.mpaz_neb.api.dto.PerfilRequest;

public interface UsuarioService {
    public UsuarioResponse ingresar(LoginRequest loginRequest);
    public UsuarioResponse actualizarPerfil(String usuario, PerfilRequest perfilRequest);
}