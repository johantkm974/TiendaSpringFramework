package com.example.demo.controller;

import com.example.demo.model.Venta;
import com.example.demo.service.VentaService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ventas")
@PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
public class VentaController {

    private final VentaService ventaService;

    public VentaController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    @GetMapping
    public List<Venta> listarVentas() {
        return ventaService.listarTodasLasVentas();
    }

    @GetMapping("/estado/{estado}")
    public List<Venta> listarVentasPorEstado(@PathVariable String estado) {
        return ventaService.listarVentasPorEstado(estado);
    }

    @GetMapping("/cliente/{idCliente}")
    public List<Venta> listarVentasPorCliente(@PathVariable Integer idCliente) {
        return ventaService.listarVentasPorCliente(idCliente);
    }

    @GetMapping("/vendedor/{idUsuario}")
    public List<Venta> listarVentasPorVendedor(@PathVariable Integer idUsuario) {
        return ventaService.listarVentasPorVendedor(idUsuario);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Venta> obtenerVenta(@PathVariable Integer id) {
        return ventaService.obtenerVentaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Venta guardarVenta(@RequestBody Venta venta) {
        return ventaService.guardarVenta(venta);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Venta actualizarVenta(@PathVariable Integer id, @RequestBody Venta venta) {
        return ventaService.actualizarVenta(id, venta);
    }

    @PatchMapping("/{id}/estado")
    public Venta actualizarEstado(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        return ventaService.actualizarEstado(id, body.get("estado"));
    }
}
