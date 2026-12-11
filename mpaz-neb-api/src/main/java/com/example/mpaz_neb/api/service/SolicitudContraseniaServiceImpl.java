package com.example.mpaz_neb.api.service;

import com.example.mpaz_neb.api.dto.SolicitudRequest;
import com.example.mpaz_neb.api.dto.SolicitudResponse;
import com.example.mpaz_neb.api.exception.ConflictoException;
import com.example.mpaz_neb.api.exception.NoEncontradoException;
import com.example.mpaz_neb.api.mapper.SolicitudContraseniaMapper;
import com.example.mpaz_neb.api.model.SolicitudContrasenia;
import com.example.mpaz_neb.api.model.Usuario;
import com.example.mpaz_neb.api.repository.SolicitudContraseniaRepository;
import com.example.mpaz_neb.api.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SolicitudContraseniaServiceImpl implements SolicitudContraseniaService {
    private final SolicitudContraseniaRepository solicitudRepository;
    private final UsuarioRepository usuarioRepository;
    private final SolicitudContraseniaMapper solicitudMapper;
    public SolicitudContraseniaServiceImpl(SolicitudContraseniaRepository solicitudRepository,
                                           UsuarioRepository usuarioRepository,
                                           SolicitudContraseniaMapper solicitudMapper) {
        this.solicitudRepository = solicitudRepository;
        this.usuarioRepository = usuarioRepository;
        this.solicitudMapper = solicitudMapper;
    }

    @Override
    @Transactional
    public SolicitudResponse crearSolicitud(SolicitudRequest solicitudRequest) {
        Usuario usuario = usuarioRepository
                .findByUsuario(solicitudRequest.getUsuario())
                .orElseThrow(() -> new NoEncontradoException("Usuario no encontrado"));
        SolicitudContrasenia solicitud = solicitudRepository
                .findFirstByUsuarioUsuarioAndEstado(usuario.getUsuario(), "pendiente")
                .orElse(SolicitudContrasenia.builder().usuario(usuario).estado("pendiente").build());
        solicitud.setContraseniaSolicitada(solicitudRequest.getContraseniaSolicitada());
        solicitud.setFecha(LocalDateTime.now());
        return solicitudMapper.toResponse(solicitudRepository.save(solicitud));
    }

    @Override
    public List<SolicitudResponse> obtenerPendientes() {
        return solicitudMapper.toResponseList(solicitudRepository.findByEstadoOrderByFechaAsc("pendiente"));
    }

    @Override
    @Transactional
    public SolicitudResponse aceptarSolicitud(Integer id) {
        SolicitudContrasenia solicitud = buscarPendiente(id);
        Usuario usuario = solicitud.getUsuario();
        usuario.setContrasenia(solicitud.getContraseniaSolicitada());
        usuarioRepository.save(usuario);
        solicitud.setEstado("aceptada");
        return solicitudMapper.toResponse(solicitudRepository.save(solicitud));
    }

    @Override
    @Transactional
    public SolicitudResponse rechazarSolicitud(Integer id) {
        SolicitudContrasenia solicitud = buscarPendiente(id);
        solicitud.setEstado("rechazada");
        return solicitudMapper.toResponse(solicitudRepository.save(solicitud));
    }

    private SolicitudContrasenia buscarPendiente(Integer id) {
        SolicitudContrasenia solicitud = solicitudRepository
                .findById(id)
                .orElseThrow(() -> new NoEncontradoException("Solicitud no encontrada"));
        if (!solicitud.getEstado().equals("pendiente")) {
            throw new ConflictoException("La solicitud ya fue " + solicitud.getEstado());
        }
        return solicitud;
    }
}