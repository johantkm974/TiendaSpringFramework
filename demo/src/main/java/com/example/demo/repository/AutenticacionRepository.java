package com.example.demo.repository;

import com.example.demo.model.Autenticacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AutenticacionRepository extends JpaRepository<Autenticacion, Integer> {
    Optional<Autenticacion> findByCorreo(String correo);
    Optional<Autenticacion> findByUsuario_IdUsuario(Integer idUsuario);
}
