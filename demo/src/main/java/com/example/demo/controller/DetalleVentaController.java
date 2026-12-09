package com.example.demo.controller;

import com.example.demo.model.DetalleVenta;
import com.example.demo.service.DetalleVentaService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/detalles-venta")
@PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
public class DetalleVentaController {

    private final DetalleVentaService detalleVentaService;

    public DetalleVentaController(DetalleVentaService detalleVentaService) {
        this.detalleVentaService = detalleVentaService;
    }

    @GetMapping
    public List<DetalleVenta> listarDetalles() {
        return detalleVentaService.listarTodosLosDetalles();
    }

    @GetMapping("/venta/{idVenta}")
    public List<DetalleVenta> listarDetallesPorVenta(@PathVariable Integer idVenta) {
        return detalleVentaService.listarDetallesPorVenta(idVenta);
    }

    @GetMapping("/producto/{idProducto}")
    public List<DetalleVenta> listarDetallesPorProducto(@PathVariable Integer idProducto) {
        return detalleVentaService.listarDetallesPorProducto(idProducto);
    }

    @GetMapping("/productos-comprados")
    public List<com.example.demo.model.Producto> listarProductosComprados() {
        return detalleVentaService.listarProductosComprados();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DetalleVenta> obtenerDetalle(@PathVariable Integer id) {
        return detalleVentaService.obtenerDetallePorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public DetalleVenta guardarDetalle(@RequestBody DetalleVenta detalleVenta) {
        return detalleVentaService.guardarDetalle(detalleVenta);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public DetalleVenta actualizarDetalle(@PathVariable Integer id, @RequestBody DetalleVenta detalleVenta) {
        return detalleVentaService.actualizarDetalle(id, detalleVenta);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminarDetalle(@PathVariable Integer id) {
        detalleVentaService.eliminarDetalle(id);
        return ResponseEntity.noContent().build();
    }
}
