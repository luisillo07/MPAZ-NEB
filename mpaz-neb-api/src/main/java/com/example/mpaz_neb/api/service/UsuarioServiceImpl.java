package com.example.mpaz_neb.api.service;

import com.example.mpaz_neb.api.dto.LoginRequest;
import com.example.mpaz_neb.api.dto.UsuarioResponse;
import com.example.mpaz_neb.api.exception.NoEncontradoException;
import com.example.mpaz_neb.api.model.Usuario;
import com.example.mpaz_neb.api.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import com.example.mpaz_neb.api.dto.PerfilRequest;
import com.example.mpaz_neb.api.exception.ConflictoException;
import com.example.mpaz_neb.api.repository.SolicitudCuentaRepository;
import jakarta.transaction.Transactional;

@Service
public class UsuarioServiceImpl implements UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final SolicitudCuentaRepository solicitudCuentaRepository;
    public UsuarioServiceImpl(UsuarioRepository usuarioRepository,
                              SolicitudCuentaRepository solicitudCuentaRepository) {
        this.usuarioRepository = usuarioRepository;
        this.solicitudCuentaRepository = solicitudCuentaRepository;
    }

    @Override
    public UsuarioResponse ingresar(LoginRequest loginRequest) {
        boolean pendiente = solicitudCuentaRepository
                .findFirstByUsuarioAndEstado(loginRequest.getUsuario(), "pendiente")
                .isPresent();
        if (pendiente) {
            throw new ConflictoException("Tu cuenta espera la aprobación del administrador");
        }
        Usuario usuario = usuarioRepository
                .findByUsuario(loginRequest.getUsuario())
                .orElseThrow(() -> new NoEncontradoException("Usuario o contraseña incorrectos"));
        if (!usuario.getContrasenia().equals(loginRequest.getContrasenia())) {
            throw new NoEncontradoException("Usuario o contraseña incorrectos");
        }
        return armarRespuesta(usuario);
    }

    @Override
    @Transactional
    public UsuarioResponse actualizarPerfil(String usuario, PerfilRequest perfilRequest) {
        Usuario cuenta = usuarioRepository
                .findByUsuario(usuario)
                .orElseThrow(() -> new NoEncontradoException("Usuario no encontrado"));
        if (!cuenta.getContrasenia().equals(perfilRequest.getContraseniaActual())) {
            throw new ConflictoException("La contraseña actual no es correcta");
        }
        cuenta.setAlias(perfilRequest.getAlias());
        if (perfilRequest.getContraseniaNueva() != null) {
            cuenta.setContrasenia(perfilRequest.getContraseniaNueva());
        }
        return armarRespuesta(usuarioRepository.save(cuenta));
    }

    private UsuarioResponse armarRespuesta(Usuario usuario) {
        return UsuarioResponse.builder()
                .usuario(usuario.getUsuario())
                .tipoUsuario(usuario.getTipoUsuario())
                .alias(usuario.getAlias())
                .build();
    }
}