package com.example.demo.service;

import com.example.demo.model.Producto;
import com.example.demo.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public List<Producto> listarTodosLosProductos() {
        return productoRepository.findAll();
    }

    public List<Producto> listarProductosActivos() {
        return productoRepository.findByEstado("ACTIVO");
    }

    public List<Producto> listarProductosPorCategoria(Integer idCategoria) {
        return productoRepository.findByCategoria_IdCategoria(idCategoria);
    }

    public Optional<Producto> obtenerProductoPorId(Integer id) {
        return productoRepository.findById(id);
    }

    public Optional<Producto> obtenerProductoPorSku(String codigoSku) {
        return productoRepository.findByCodigoSku(codigoSku);
    }

    public Producto guardarProducto(Producto producto) {
        return productoRepository.save(producto);
    }

    public Producto actualizarProducto(Integer id, Producto productoDetalles) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + id));
        producto.setCategoria(productoDetalles.getCategoria());
        producto.setCodigoSku(productoDetalles.getCodigoSku());
        producto.setNombre(productoDetalles.getNombre());
        producto.setDescripcion(productoDetalles.getDescripcion());
        producto.setPrecio(productoDetalles.getPrecio());
        producto.setStock(productoDetalles.getStock());
        producto.setMarca(productoDetalles.getMarca());
        producto.setImagen(productoDetalles.getImagen());
        producto.setImagenes(productoDetalles.getImagenes());
        producto.setEstado(productoDetalles.getEstado());
        return productoRepository.save(producto);
    }

    public Producto desactivarProducto(Integer id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + id));
        producto.setEstado("INACTIVO");
        return productoRepository.save(producto);
    }

    public Producto actualizarEstado(Integer id, String estado) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + id));
        producto.setEstado(estado);
        return productoRepository.save(producto);
    }
}
