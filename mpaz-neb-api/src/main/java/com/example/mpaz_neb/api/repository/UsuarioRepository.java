package com.example.mpaz_neb.api.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.mpaz_neb.api.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByUsuario(String usuario);
}