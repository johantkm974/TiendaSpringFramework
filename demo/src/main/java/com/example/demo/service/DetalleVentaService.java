package com.example.demo.service;

import com.example.demo.model.DetalleVenta;
import com.example.demo.model.Producto;
import com.example.demo.repository.DetalleVentaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DetalleVentaService {

    private final DetalleVentaRepository detalleVentaRepository;

    public DetalleVentaService(DetalleVentaRepository detalleVentaRepository) {
        this.detalleVentaRepository = detalleVentaRepository;
    }

    public List<DetalleVenta> listarTodosLosDetalles() {
        return detalleVentaRepository.findAll();
    }

    public List<DetalleVenta> listarDetallesPorVenta(Integer idVenta) {
        return detalleVentaRepository.findByVenta_IdVenta(idVenta);
    }

    public List<DetalleVenta> listarDetallesPorProducto(Integer idProducto) {
        return detalleVentaRepository.findByProducto_IdProducto(idProducto);
    }

    public List<Producto> listarProductosComprados() {
        return detalleVentaRepository.findProductosComprados();
    }

    public Optional<DetalleVenta> obtenerDetallePorId(Integer id) {
        return detalleVentaRepository.findById(id);
    }

    public DetalleVenta guardarDetalle(DetalleVenta detalleVenta) {
        detalleVenta.calcularSubtotal();
        return detalleVentaRepository.save(detalleVenta);
    }

    public DetalleVenta actualizarDetalle(Integer id, DetalleVenta detalleDetalles) {
        DetalleVenta detalleVenta = detalleVentaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Detalle de venta no encontrado con id: " + id));
        detalleVenta.setVenta(detalleDetalles.getVenta());
        detalleVenta.setProducto(detalleDetalles.getProducto());
        detalleVenta.setCantidad(detalleDetalles.getCantidad());
        detalleVenta.setPrecioUnitario(detalleDetalles.getPrecioUnitario());
        detalleVenta.calcularSubtotal();
        return detalleVentaRepository.save(detalleVenta);
    }

    public void eliminarDetalle(Integer id) {
        DetalleVenta detalleVenta = detalleVentaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Detalle de venta no encontrado con id: " + id));
        detalleVentaRepository.delete(detalleVenta);
    }
}
