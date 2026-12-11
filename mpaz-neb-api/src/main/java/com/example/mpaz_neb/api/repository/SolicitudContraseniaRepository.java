package com.example.mpaz_neb.api.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.mpaz_neb.api.model.SolicitudContrasenia;

public interface SolicitudContraseniaRepository extends JpaRepository<SolicitudContrasenia, Integer> {
    List<SolicitudContrasenia> findByEstadoOrderByFechaAsc(String estado);
    Optional<SolicitudContrasenia> findFirstByUsuarioUsuarioAndEstado(String usuario, String estado);
}