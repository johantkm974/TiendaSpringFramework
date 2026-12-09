package com.example.demo.repository;

import com.example.demo.model.ContenidoPagina;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ContenidoPaginaRepository extends JpaRepository<ContenidoPagina, Integer> {
    List<ContenidoPagina> findByVistaAndActivo(String vista, String activo);
    List<ContenidoPagina> findByVista(String vista);
    Optional<ContenidoPagina> findByVistaAndClaveAndActivo(String vista, String clave, String activo);
    Optional<ContenidoPagina> findByVistaAndClave(String vista, String clave);
}
