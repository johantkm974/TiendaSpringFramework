package com.example.demo.controller;

import com.example.demo.model.Promocion;
import com.example.demo.service.PromocionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** CRUD de promociones del panel administrador (/api/admin/promociones). */
@RestController
@RequestMapping("/api/admin/promociones")
public class AdminPromocionController {

    private final PromocionService promocionService;

    public AdminPromocionController(PromocionService promocionService) {
        this.promocionService = promocionService;
    }

    @GetMapping
    public List<Promocion> listar() {
        return promocionService.listarTodas();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Promocion> obtener(@PathVariable Integer id) {
        return promocionService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Promocion promocion) {
        try {
            return ResponseEntity.ok(promocionService.crear(promocion));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", ex.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editar(@PathVariable Integer id, @RequestBody Promocion promocion) {
        try {
            return promocionService.editar(id, promocion)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", ex.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!promocionService.eliminar(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
