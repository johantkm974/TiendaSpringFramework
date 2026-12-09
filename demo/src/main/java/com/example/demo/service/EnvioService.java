package com.example.demo.service;

import com.example.demo.model.Envio;
import com.example.demo.repository.EnvioRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EnvioService {

    private final EnvioRepository envioRepository;

    public EnvioService(EnvioRepository envioRepository) {
        this.envioRepository = envioRepository;
    }

    public List<Envio> listarTodosLosEnvios() {
        return envioRepository.findAll();
    }

    public List<Envio> listarEnviosPorEstado(String estadoEnvio) {
        return envioRepository.findByEstadoEnvio(estadoEnvio);
    }

    public Optional<Envio> obtenerEnvioPorId(Integer id) {
        return envioRepository.findById(id);
    }

    public Optional<Envio> obtenerEnvioPorVenta(Integer idVenta) {
        return envioRepository.findByVenta_IdVenta(idVenta);
    }

    public Envio guardarEnvio(Envio envio) {
        return envioRepository.save(envio);
    }

    public Envio actualizarEnvio(Integer id, Envio envioDetalles) {
        Envio envio = envioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Envio no encontrado con id: " + id));
        envio.setVenta(envioDetalles.getVenta());
        envio.setDireccionEntrega(envioDetalles.getDireccionEntrega());
        envio.setDistrito(envioDetalles.getDistrito());
        envio.setFechaDespacho(envioDetalles.getFechaDespacho());
        envio.setFechaEntrega(envioDetalles.getFechaEntrega());
        envio.setCostoEnvio(envioDetalles.getCostoEnvio());
        envio.setEstadoEnvio(envioDetalles.getEstadoEnvio());
        return envioRepository.save(envio);
    }

    public Envio actualizarEstado(Integer id, String estadoEnvio) {
        Envio envio = envioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Envio no encontrado con id: " + id));
        envio.setEstadoEnvio(estadoEnvio);
        return envioRepository.save(envio);
    }
}
