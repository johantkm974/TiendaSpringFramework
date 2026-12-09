package com.example.demo.service;

import com.example.demo.repository.ClienteRepository;
import com.example.demo.repository.EnvioRepository;
import com.example.demo.repository.ProductoRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.repository.VentaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Service
public class DashboardService {

    private final ProductoRepository productoRepository;
    private final VentaRepository ventaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final EnvioRepository envioRepository;

    public DashboardService(
            ProductoRepository productoRepository,
            VentaRepository ventaRepository,
            UsuarioRepository usuarioRepository,
            ClienteRepository clienteRepository,
            EnvioRepository envioRepository) {
        this.productoRepository = productoRepository;
        this.ventaRepository = ventaRepository;
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.envioRepository = envioRepository;
    }

    public Map<String, Object> resumen() {
        BigDecimal totalVentas = ventaRepository.findAll().stream()
                .map(venta -> venta.getTotal() == null ? BigDecimal.ZERO : venta.getTotal())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int stockTotal = productoRepository.findAll().stream()
                .mapToInt(producto -> producto.getStock() == null ? 0 : producto.getStock())
                .sum();
        long bajoStock = productoRepository.findAll().stream()
                .filter(producto -> producto.getStock() != null && producto.getStock() <= 5)
                .count();

        return Map.of(
                "productos", productoRepository.count(),
                "stockTotal", stockTotal,
                "ventas", ventaRepository.count(),
                "totalVentas", totalVentas,
                "usuariosActivos", usuarioRepository.findByEstado("ACTIVO").size(),
                "clientesActivos", clienteRepository.findByEstado("ACTIVO").size(),
                "enviosActivos", envioRepository.findAll().stream()
                        .filter(envio -> !"ENTREGADO".equals(envio.getEstadoEnvio()))
                        .count(),
                "bajoStock", bajoStock
        );
    }
}
