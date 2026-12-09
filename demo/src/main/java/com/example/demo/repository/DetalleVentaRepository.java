package com.example.demo.repository;

import com.example.demo.model.DetalleVenta;
import com.example.demo.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Integer> {
    List<DetalleVenta> findByVenta_IdVenta(Integer idVenta);
    List<DetalleVenta> findByProducto_IdProducto(Integer idProducto);

    @Query("SELECT DISTINCT d.producto FROM DetalleVenta d WHERE d.producto.estado = 'ACTIVO'")
    List<Producto> findProductosComprados();
}
