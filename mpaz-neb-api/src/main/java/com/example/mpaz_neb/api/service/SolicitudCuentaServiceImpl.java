package com.example.mpaz_neb.api.service;

import com.example.mpaz_neb.api.dto.AsignarRolRequest;
import com.example.mpaz_neb.api.dto.SolicitudCuentaRequest;
import com.example.mpaz_neb.api.dto.SolicitudCuentaResponse;
import com.example.mpaz_neb.api.exception.ConflictoException;
import com.example.mpaz_neb.api.exception.NoEncontradoException;
import com.example.mpaz_neb.api.mapper.SolicitudCuentaMapper;
import com.example.mpaz_neb.api.model.Estudiante;
import com.example.mpaz_neb.api.model.SolicitudCuenta;
import com.example.mpaz_neb.api.model.Usuario;
import com.example.mpaz_neb.api.repository.EstudianteRepository;
import com.example.mpaz_neb.api.repository.SolicitudCuentaRepository;
import com.example.mpaz_neb.api.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SolicitudCuentaServiceImpl implements SolicitudCuentaService {
    private final SolicitudCuentaRepository solicitudRepository;
    private final UsuarioRepository usuarioRepository;
    private final EstudianteRepository estudianteRepository;
    private final SolicitudCuentaMapper solicitudMapper;
    private final List<String> rolesPermitidos = List.of("estudiante", "docente", "asistente");
    public SolicitudCuentaServiceImpl(SolicitudCuentaRepository solicitudRepository,
                                      UsuarioRepository usuarioRepository,
                                      EstudianteRepository estudianteRepository,
                                      SolicitudCuentaMapper solicitudMapper) {
        this.solicitudRepository = solicitudRepository;
        this.usuarioRepository = usuarioRepository;
        this.estudianteRepository = estudianteRepository;
        this.solicitudMapper = solicitudMapper;
    }

    @Override
    @Transactional
    public SolicitudCuentaResponse crearSolicitud(SolicitudCuentaRequest solicitudRequest) {
        boolean existe = usuarioRepository.findByUsuario(solicitudRequest.getUsuario()).isPresent();
        boolean pendiente = solicitudRepository
                .findFirstByUsuarioAndEstado(solicitudRequest.getUsuario(), "pendiente")
                .isPresent();
        if (existe || pendiente) {
            throw new ConflictoException("Ese usuario ya existe");
        }
        SolicitudCuenta solicitud = SolicitudCuenta.builder()
                .usuario(solicitudRequest.getUsuario())
                .contrasenia(solicitudRequest.getContrasenia())
                .alias(solicitudRequest.getAlias())
                .nombre(solicitudRequest.getNombre())
                .curso(solicitudRequest.getCurso())
                .estado("pendiente")
                .fecha(LocalDateTime.now())
                .build();
        return solicitudMapper.toResponse(solicitudRepository.save(solicitud));
    }

    @Override
    public List<SolicitudCuentaResponse> obtenerPendientes() {
        return solicitudMapper.toResponseList(solicitudRepository.findByEstadoOrderByFechaAsc("pendiente"));
    }

    @Override
    @Transactional
    public SolicitudCuentaResponse aceptarSolicitud(Integer id, AsignarRolRequest rolRequest) {
        SolicitudCuenta solicitud = buscarPendiente(id);
        if (!rolesPermitidos.contains(rolRequest.getTipoUsuario())) {
            throw new ConflictoException("Ese rol no se puede asignar");
        }
        if (usuarioRepository.findByUsuario(solicitud.getUsuario()).isPresent()) {
            throw new ConflictoException("Ese usuario ya existe");
        }
        boolean esEstudiante = rolRequest.getTipoUsuario().equals("estudiante");
        if (esEstudiante && (solicitud.getNombre() == null || solicitud.getNombre().isBlank()
                || solicitud.getCurso() == null || solicitud.getCurso().isBlank())) {
            throw new ConflictoException("Para un estudiante faltan el nombre o el curso");
        }
        usuarioRepository.save(Usuario.builder()
                .usuario(solicitud.getUsuario())
                .contrasenia(solicitud.getContrasenia())
                .tipoUsuario(rolRequest.getTipoUsuario())
                .alias(solicitud.getAlias())
                .build());
        if (esEstudiante) {
            String codigo = siguienteCodigoEstudiante();
            estudianteRepository.save(Estudiante.builder()
                    .codigo(codigo)
                    .nombre(solicitud.getNombre())
                    .usuario(solicitud.getUsuario())
                    .curso(solicitud.getCurso())
                    .build());
            solicitud.setCodigoEstudiante(codigo);
        }
        solicitud.setTipoUsuario(rolRequest.getTipoUsuario());
        solicitud.setEstado("aceptada");
        return solicitudMapper.toResponse(solicitudRepository.save(solicitud));
    }

    @Override
    @Transactional
    public void rechazarSolicitud(Integer id) {
        SolicitudCuenta solicitud = buscarPendiente(id);
        solicitudRepository.delete(solicitud);
    }

    private String siguienteCodigoEstudiante() {
        long numero = estudianteRepository.count() + 1;
        String codigo = String.format("EST-%03d", numero);
        while (estudianteRepository.findByCodigo(codigo).isPresent()) {
            numero = numero + 1;
            codigo = String.format("EST-%03d", numero);
        }
        return codigo;
    }

    private SolicitudCuenta buscarPendiente(Integer id) {
        SolicitudCuenta solicitud = solicitudRepository
                .findById(id)
                .orElseThrow(() -> new NoEncontradoException("Solicitud no encontrada"));
        if (!solicitud.getEstado().equals("pendiente")) {
            throw new ConflictoException("La solicitud ya fue " + solicitud.getEstado());
        }
        return solicitud;
    }
}