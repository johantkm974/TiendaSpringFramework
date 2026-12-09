package com.example.demo.controller;

import com.example.demo.model.Producto;
import com.example.demo.service.ProductoService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public List<Producto> listarProductos() {
        return productoService.listarTodosLosProductos();
    }

    @GetMapping("/activos")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public List<Producto> listarProductosActivos() {
        return productoService.listarProductosActivos();
    }

    @GetMapping("/categoria/{idCategoria}")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public List<Producto> listarProductosPorCategoria(@PathVariable Integer idCategoria) {
        return productoService.listarProductosPorCategoria(idCategoria);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public ResponseEntity<Producto> obtenerProducto(@PathVariable Integer id) {
        return productoService.obtenerProductoPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/sku/{codigoSku}")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public ResponseEntity<Producto> obtenerProductoPorSku(@PathVariable String codigoSku) {
        return productoService.obtenerProductoPorSku(codigoSku)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Producto guardarProducto(@RequestBody Producto producto) {
        return productoService.guardarProducto(producto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Producto actualizarProducto(@PathVariable Integer id, @RequestBody Producto producto) {
        return productoService.actualizarProducto(id, producto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Producto desactivarProducto(@PathVariable Integer id) {
        return productoService.desactivarProducto(id);
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public Producto actualizarEstado(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        return productoService.actualizarEstado(id, body.get("estado"));
    }
}
