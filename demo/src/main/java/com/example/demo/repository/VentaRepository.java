package com.example.demo.repository;

import com.example.demo.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VentaRepository extends JpaRepository<Venta, Integer> {
    List<Venta> findByEstado(String estado);
    List<Venta> findByCliente_IdCliente(Integer idCliente);
    List<Venta> findByVendedor_IdUsuario(Integer idUsuario);
}
