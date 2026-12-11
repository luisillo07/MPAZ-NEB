package com.example.mpaz_neb.api.service;

import com.example.mpaz_neb.api.dto.LoginRequest;
import com.example.mpaz_neb.api.dto.UsuarioResponse;

public interface UsuarioService {
    public UsuarioResponse ingresar(LoginRequest loginRequest);
}