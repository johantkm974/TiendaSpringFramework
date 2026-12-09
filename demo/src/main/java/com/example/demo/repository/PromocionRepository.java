package com.example.demo.repository;

import com.example.demo.model.Promocion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PromocionRepository extends JpaRepository<Promocion, Integer> {

    List<Promocion> findByEstado(String estado);

    @Query("SELECT p FROM Promocion p WHERE p.estado = 'ACTIVO' AND p.tipo = :tipo AND p.idReferencia = :idReferencia")
    List<Promocion> findActivas(@Param("tipo") String tipo, @Param("idReferencia") Integer idReferencia);
}
