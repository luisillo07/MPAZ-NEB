package com.example.mpaz_neb.api.service;

import com.example.mpaz_neb.api.dto.LoginRequest;
import com.example.mpaz_neb.api.dto.UsuarioResponse;
import com.example.mpaz_neb.api.exception.NoEncontradoException;
import com.example.mpaz_neb.api.model.Usuario;
import com.example.mpaz_neb.api.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

@Service
public class UsuarioServiceImpl implements UsuarioService {
    private final UsuarioRepository usuarioRepository;
    public UsuarioServiceImpl(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UsuarioResponse ingresar(LoginRequest loginRequest) {
        Usuario usuario = usuarioRepository
                .findByUsuario(loginRequest.getUsuario())
                .orElseThrow(() -> new NoEncontradoException("Usuario o contraseña incorrectos"));
        if (!usuario.getContrasenia().equals(loginRequest.getContrasenia())) {
            throw new NoEncontradoException("Usuario o contraseña incorrectos");
        }
        return UsuarioResponse.builder()
                .usuario(usuario.getUsuario())
                .tipoUsuario(usuario.getTipoUsuario())
                .build();
    }
}