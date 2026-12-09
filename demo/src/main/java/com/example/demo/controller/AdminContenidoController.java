package com.example.demo.controller;

import com.example.demo.model.Banner;
import com.example.demo.model.ContenidoPagina;
import com.example.demo.service.CloudinaryService;
import com.example.demo.service.ContenidoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminContenidoController {

    private final ContenidoService contenidoService;
    private final CloudinaryService cloudinaryService;

    public AdminContenidoController(ContenidoService contenidoService, CloudinaryService cloudinaryService) {
        this.contenidoService = contenidoService;
        this.cloudinaryService = cloudinaryService;
    }

    // === BANNERS ===

    @GetMapping("/banners")
    public ResponseEntity<List<Banner>> listarBanners() {
        return ResponseEntity.ok(contenidoService.obtenerTodosBanners());
    }

    @GetMapping("/banners/{id}")
    public ResponseEntity<Banner> obtenerBanner(@PathVariable Integer id) {
        Banner banner = contenidoService.obtenerBannerPorId(id);
        if (banner == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(banner);
    }

    @PostMapping("/banners")
    public ResponseEntity<Banner> crearBanner(@RequestBody Banner banner) {
        return ResponseEntity.ok(contenidoService.crearBanner(banner));
    }

    @PutMapping("/banners/{id}")
    public ResponseEntity<Banner> editarBanner(@PathVariable Integer id, @RequestBody Banner banner) {
        Banner editado = contenidoService.editarBanner(id, banner);
        if (editado == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(editado);
    }

    @DeleteMapping("/banners/{id}")
    public ResponseEntity<Void> eliminarBanner(@PathVariable Integer id) {
        contenidoService.eliminarBanner(id);
        return ResponseEntity.noContent().build();
    }

    // === CONTENIDO ===

    @GetMapping("/contenido")
    public ResponseEntity<List<ContenidoPagina>> listarContenido(@RequestParam(required = false) String vista) {
        if (vista != null && !vista.isEmpty()) {
            return ResponseEntity.ok(contenidoService.obtenerContenidoPorVista(vista));
        }
        return ResponseEntity.ok(contenidoService.obtenerTodoContenido());
    }

    @GetMapping("/contenido/{id}")
    public ResponseEntity<ContenidoPagina> obtenerContenido(@PathVariable Integer id) {
        ContenidoPagina contenido = contenidoService.obtenerContenidoPorId(id);
        if (contenido == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(contenido);
    }

    @PostMapping("/contenido")
    public ResponseEntity<ContenidoPagina> crearContenido(@RequestBody ContenidoPagina contenido) {
        return ResponseEntity.ok(contenidoService.crearContenido(contenido));
    }

    @PutMapping("/contenido/{id}")
    public ResponseEntity<ContenidoPagina> editarContenido(@PathVariable Integer id, @RequestBody ContenidoPagina contenido) {
        ContenidoPagina editado = contenidoService.editarContenido(id, contenido);
        if (editado == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(editado);
    }

    @DeleteMapping("/contenido/{id}")
    public ResponseEntity<Void> eliminarContenido(@PathVariable Integer id) {
        contenidoService.eliminarContenido(id);
        return ResponseEntity.noContent().build();
    }

    // === UPLOAD ===

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> subirImagen(@RequestParam("file") MultipartFile file) {
        try {
            String url = cloudinaryService.subirImagen(file);
            return ResponseEntity.ok(Map.of("url", url));
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se pudo subir la imagen: " + e.getMessage()));
        }
    }
}
