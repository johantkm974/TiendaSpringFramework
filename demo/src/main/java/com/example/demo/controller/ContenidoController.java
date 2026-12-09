package com.example.demo.controller;

import com.example.demo.model.Banner;
import com.example.demo.service.ContenidoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contenido")
public class ContenidoController {

    private final ContenidoService contenidoService;

    public ContenidoController(ContenidoService contenidoService) {
        this.contenidoService = contenidoService;
    }

    @GetMapping("/banners")
    public ResponseEntity<List<Banner>> obtenerBanners(@RequestParam(defaultValue = "home") String pagina) {
        return ResponseEntity.ok(contenidoService.obtenerBannersActivos(pagina));
    }

    @GetMapping("/{vista}")
    public ResponseEntity<Map<String, String>> obtenerContenido(@PathVariable String vista) {
        return ResponseEntity.ok(contenidoService.obtenerContenidoVista(vista));
    }

    @GetMapping("/{vista}/{clave}")
    public ResponseEntity<String> obtenerContenidoClave(
            @PathVariable String vista,
            @PathVariable String clave) {
        String valor = contenidoService.obtenerContenidoClave(vista, clave);
        return ResponseEntity.ok(valor);
    }
}
