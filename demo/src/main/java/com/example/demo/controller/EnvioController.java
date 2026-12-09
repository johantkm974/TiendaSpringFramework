package com.example.demo.controller;

import com.example.demo.model.Envio;
import com.example.demo.service.EnvioService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/envios")
@PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
public class EnvioController {

    private final EnvioService envioService;

    public EnvioController(EnvioService envioService) {
        this.envioService = envioService;
    }

    @GetMapping
    public List<Envio> listarEnvios() {
        return envioService.listarTodosLosEnvios();
    }

    @GetMapping("/estado/{estadoEnvio}")
    public List<Envio> listarEnviosPorEstado(@PathVariable String estadoEnvio) {
        return envioService.listarEnviosPorEstado(estadoEnvio);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Envio> obtenerEnvio(@PathVariable Integer id) {
        return envioService.obtenerEnvioPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/venta/{idVenta}")
    public ResponseEntity<Envio> obtenerEnvioPorVenta(@PathVariable Integer idVenta) {
        return envioService.obtenerEnvioPorVenta(idVenta)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Envio guardarEnvio(@RequestBody Envio envio) {
        return envioService.guardarEnvio(envio);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Envio actualizarEnvio(@PathVariable Integer id, @RequestBody Envio envio) {
        return envioService.actualizarEnvio(id, envio);
    }

    @PatchMapping("/{id}/estado")
    public Envio actualizarEstado(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        return envioService.actualizarEstado(id, body.get("estadoEnvio"));
    }
}
