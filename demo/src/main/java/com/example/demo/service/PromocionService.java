package com.example.demo.service;

import com.example.demo.model.Producto;
import com.example.demo.model.Promocion;
import com.example.demo.repository.CategoriaRepository;
import com.example.demo.repository.ProductoRepository;
import com.example.demo.repository.PromocionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class PromocionService {

    public static final String TIPO_PRODUCTO = "PRODUCTO";
    public static final String TIPO_CATEGORIA = "CATEGORIA";

    private final PromocionRepository promocionRepository;
    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public PromocionService(
            PromocionRepository promocionRepository,
            ProductoRepository productoRepository,
            CategoriaRepository categoriaRepository) {
        this.promocionRepository = promocionRepository;
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    // === Resolución de promoción para un producto ===

    /**
     * Mejor promoción vigente del producto: la del producto específico gana
     * sobre la de categoría; si hay varias, la de mayor porcentaje.
     */
    public Optional<Promocion> promocionDe(Producto producto) {
        if (producto == null || producto.getIdProducto() == null) {
            return Optional.empty();
        }
        List<Promocion> candidatas = new java.util.ArrayList<>(
                promocionRepository.findActivas(TIPO_PRODUCTO, producto.getIdProducto()));
        if (producto.getCategoria() != null && producto.getCategoria().getIdCategoria() != null) {
            candidatas.addAll(promocionRepository.findActivas(TIPO_CATEGORIA, producto.getCategoria().getIdCategoria()));
        }
        return candidatas.stream()
                .filter(Promocion::isVigente)
                .filter(p -> p.getPorcentaje() != null && p.getPorcentaje().signum() > 0)
                .max(Comparator.comparing(Promocion::getPorcentaje));
    }

    public boolean enPromocion(Producto producto) {
        return promocionDe(producto).isPresent();
    }

    /** Precio final que paga el cliente (con descuento si hay promoción vigente). */
    public BigDecimal precioFinal(Producto producto) {
        Optional<Promocion> promocion = promocionDe(producto);
        if (promocion.isEmpty()) {
            return producto.getPrecio();
        }
        return aplicarDescuento(producto.getPrecio(), promocion.get().getPorcentaje());
    }

    public static BigDecimal aplicarDescuento(BigDecimal precio, BigDecimal porcentaje) {
        BigDecimal factor = BigDecimal.valueOf(100)
                .subtract(porcentaje)
                .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        return precio.multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    // === Promociones activas para el frontend público ===

    public List<Promocion> promocionesVigentes() {
        return promocionRepository.findByEstado("ACTIVO").stream()
                .filter(Promocion::isVigente)
                .filter(p -> p.getPorcentaje() != null && p.getPorcentaje().signum() > 0)
                .toList();
    }

    // === CRUD (panel administrador) ===

    public List<Promocion> listarTodas() {
        return promocionRepository.findAll();
    }

    public Optional<Promocion> obtenerPorId(Integer id) {
        return promocionRepository.findById(id);
    }

    public Promocion crear(Promocion promocion) {
        validar(promocion);
        promocion.setIdPromocion(null);
        return promocionRepository.save(promocion);
    }

    public Optional<Promocion> editar(Integer id, Promocion datos) {
        return promocionRepository.findById(id).map(existente -> {
            validar(datos);
            existente.setTipo(datos.getTipo());
            existente.setIdReferencia(datos.getIdReferencia());
            existente.setNombre(datos.getNombre());
            existente.setMensaje(datos.getMensaje());
            existente.setPorcentaje(datos.getPorcentaje());
            existente.setFechaInicio(datos.getFechaInicio());
            existente.setFechaFin(datos.getFechaFin());
            existente.setEstado(datos.getEstado() == null ? "ACTIVO" : datos.getEstado());
            return promocionRepository.save(existente);
        });
    }

    public boolean eliminar(Integer id) {
        if (!promocionRepository.existsById(id)) {
            return false;
        }
        promocionRepository.deleteById(id);
        return true;
    }

    private void validar(Promocion promocion) {
        if (promocion == null) {
            throw new IllegalArgumentException("Promocion invalida");
        }
        String tipo = promocion.getTipo();
        if (!TIPO_PRODUCTO.equals(tipo) && !TIPO_CATEGORIA.equals(tipo)) {
            throw new IllegalArgumentException("El tipo debe ser PRODUCTO o CATEGORIA");
        }
        if (promocion.getPorcentaje() == null
                || promocion.getPorcentaje().signum() <= 0
                || promocion.getPorcentaje().compareTo(new BigDecimal("100")) >= 0) {
            throw new IllegalArgumentException("El porcentaje debe estar entre 0 y 100 (exclusivo)");
        }
        if (promocion.getIdReferencia() == null) {
            throw new IllegalArgumentException("Debes indicar el producto o la categoria");
        }
        if (TIPO_PRODUCTO.equals(tipo)) {
            productoRepository.findById(promocion.getIdReferencia())
                    .orElseThrow(() -> new IllegalArgumentException("El producto indicado no existe"));
        } else {
            categoriaRepository.findById(promocion.getIdReferencia())
                    .orElseThrow(() -> new IllegalArgumentException("La categoria indicada no existe"));
        }
        if (promocion.getFechaInicio() != null && promocion.getFechaFin() != null
                && promocion.getFechaFin().isBefore(promocion.getFechaInicio())) {
            throw new IllegalArgumentException("La fecha fin no puede ser anterior a la fecha inicio");
        }
    }
}
