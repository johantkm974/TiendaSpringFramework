package com.example.demo.service;

import com.example.demo.model.Venta;
import com.example.demo.repository.VentaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VentaService {

    private final VentaRepository ventaRepository;

    public VentaService(VentaRepository ventaRepository) {
        this.ventaRepository = ventaRepository;
    }

    public List<Venta> listarTodasLasVentas() {
        return ventaRepository.findAll();
    }

    public List<Venta> listarVentasPorEstado(String estado) {
        return ventaRepository.findByEstado(estado);
    }

    public List<Venta> listarVentasPorCliente(Integer idCliente) {
        return ventaRepository.findByCliente_IdCliente(idCliente);
    }

    public List<Venta> listarVentasPorVendedor(Integer idUsuario) {
        return ventaRepository.findByVendedor_IdUsuario(idUsuario);
    }

    public Optional<Venta> obtenerVentaPorId(Integer id) {
        return ventaRepository.findById(id);
    }

    public Venta guardarVenta(Venta venta) {
        return ventaRepository.save(venta);
    }

    public Venta actualizarVenta(Integer id, Venta ventaDetalles) {
        Venta venta = ventaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada con id: " + id));
        venta.setCliente(ventaDetalles.getCliente());
        venta.setVendedor(ventaDetalles.getVendedor());
        venta.setFechaVenta(ventaDetalles.getFechaVenta());
        venta.setTotal(ventaDetalles.getTotal());
        venta.setEstado(ventaDetalles.getEstado());
        return ventaRepository.save(venta);
    }

    public Venta actualizarEstado(Integer id, String estado) {
        Venta venta = ventaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada con id: " + id));
        venta.setEstado(estado);
        return ventaRepository.save(venta);
    }
}
