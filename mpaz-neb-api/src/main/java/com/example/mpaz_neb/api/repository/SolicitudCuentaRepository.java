package com.example.mpaz_neb.api.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.mpaz_neb.api.model.SolicitudCuenta;

public interface SolicitudCuentaRepository extends JpaRepository<SolicitudCuenta, Integer> {
    List<SolicitudCuenta> findByEstadoOrderByFechaAsc(String estado);
    Optional<SolicitudCuenta> findFirstByUsuarioAndEstado(String usuario, String estado);
}