package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.model.Producto;
import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {
    Optional<Producto> findByCodigoSku(String codigoSku);
    List<Producto> findByEstado(String estado);
    List<Producto> findByCategoria_IdCategoria(Integer idCategoria);
}
