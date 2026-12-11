package com.example.demo.service;

import com.example.demo.model.Cliente;
import com.example.demo.model.ClienteAutenticacion;
import com.example.demo.model.DetalleVenta;
import com.example.demo.model.Envio;
import com.example.demo.model.Producto;
import com.example.demo.model.Promocion;
import com.example.demo.model.Venta;
import com.example.demo.repository.ClienteAutenticacionRepository;
import com.example.demo.repository.ClienteRepository;
import com.example.demo.repository.DetalleVentaRepository;
import com.example.demo.repository.EnvioRepository;
import com.example.demo.repository.ProductoRepository;
import com.example.demo.repository.VentaRepository;
import com.example.demo.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class TiendaService {

    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;
    private final ClienteAutenticacionRepository clienteAutenticacionRepository;
    private final VentaRepository ventaRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final EnvioRepository envioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final PagoService pagoService;
    private final PromocionService promocionService;

    public TiendaService(
            ProductoRepository productoRepository,
            ClienteRepository clienteRepository,
            ClienteAutenticacionRepository clienteAutenticacionRepository,
            VentaRepository ventaRepository,
            DetalleVentaRepository detalleVentaRepository,
            EnvioRepository envioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            PagoService pagoService,
            PromocionService promocionService) {
        this.productoRepository = productoRepository;
        this.clienteRepository = clienteRepository;
        this.clienteAutenticacionRepository = clienteAutenticacionRepository;
        this.ventaRepository = ventaRepository;
        this.detalleVentaRepository = detalleVentaRepository;
        this.envioRepository = envioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.pagoService = pagoService;
        this.promocionService = promocionService;
    }

    public List<ProductoTiendaResponse> listarProductos() {
        return productoRepository.findByEstado("ACTIVO").stream()
                .filter(producto -> producto.getStock() != null && producto.getStock() > 0)
                .map(producto -> ProductoTiendaResponse.from(producto, promocionService.promocionDe(producto).orElse(null)))
                .toList();
    }

    public ProductoTiendaResponse obtenerProducto(Integer idProducto) {
        Producto producto = productoRepository.findById(idProducto)
                .filter(item -> "ACTIVO".equals(item.getEstado()))
                .orElseThrow(() -> new IllegalArgumentException("Producto no disponible"));
        return ProductoTiendaResponse.from(producto, promocionService.promocionDe(producto).orElse(null));
    }

    /** Destacados: productos comprados, CON promociones primero. */
    public List<ProductoTiendaResponse> listarDestacados(List<Producto> productos) {
        return productos.stream()
                .map(producto -> ProductoTiendaResponse.from(producto, promocionService.promocionDe(producto).orElse(null)))
                .sorted((a, b) -> Boolean.compare(Boolean.TRUE.equals(b.enPromocion()), Boolean.TRUE.equals(a.enPromocion())))
                .toList();
    }

    /** Promociones vigentes para el mensaje de oferta del frontend. */
    public List<Map<String, Object>> promocionesVigentes() {
        return promocionService.promocionesVigentes().stream()
                .map(promo -> {
                    Map<String, Object> dato = new java.util.HashMap<>();
                    dato.put("idPromocion", promo.getIdPromocion());
                    dato.put("tipo", promo.getTipo());
                    dato.put("idReferencia", promo.getIdReferencia());
                    dato.put("nombre", promo.getNombre());
                    dato.put("mensaje", promo.getMensaje());
                    dato.put("porcentaje", promo.getPorcentaje());
                    dato.put("fechaFin", promo.getFechaFin());
                    return dato;
                })
                .toList();
    }

    @Transactional
    public Map<String, Object> registrarCliente(RegistroClienteRequest request) {
        clienteRepository.findByCorreo(request.correo())
                .ifPresent(cliente -> {
                    throw new IllegalArgumentException("El correo ya esta registrado");
                });

        Cliente cliente = new Cliente();
        cliente.setNombres(request.nombres());
        cliente.setApellidos(request.apellidos());
        cliente.setCorreo(request.correo());
        cliente.setTelefono(request.telefono());
        cliente.setDireccion(request.direccion());
        cliente.setEstado("ACTIVO");
        Cliente clienteGuardado = clienteRepository.save(cliente);

        ClienteAutenticacion autenticacion = new ClienteAutenticacion();
        autenticacion.setCliente(clienteGuardado);
        autenticacion.setCorreo(request.correo());
        autenticacion.setPasswordHash(passwordEncoder.encode(request.contrasena()));
        autenticacion.setUltimoAcceso(LocalDateTime.now());
        clienteAutenticacionRepository.save(autenticacion);

        return sesionCliente(clienteGuardado, request.correo());
    }

    @Transactional
    public Map<String, Object> loginCliente(LoginClienteRequest request) {
        ClienteAutenticacion autenticacion = clienteAutenticacionRepository.findByCorreo(request.correo())
                .orElseThrow(() -> new IllegalArgumentException("Credenciales invalidas"));

        if (!passwordEncoder.matches(request.contrasena(), autenticacion.getPasswordHash())) {
            throw new IllegalArgumentException("Credenciales invalidas");
        }

        autenticacion.setUltimoAcceso(LocalDateTime.now());
        clienteAutenticacionRepository.save(autenticacion);

        return sesionCliente(autenticacion.getCliente(), autenticacion.getCorreo());
    }

    @Transactional
    public VentaClienteResponse checkout(String correoCliente, CheckoutRequest request) {
        if (request.items() == null || request.items().isEmpty()) {
            throw new IllegalArgumentException("El carrito esta vacio");
        }

        Cliente cliente = clienteRepository.findByCorreo(correoCliente)
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));

        Venta venta = new Venta();
        venta.setCliente(cliente);
        venta.setVendedor(null);
        venta.setEstado("PENDIENTE_PAGO");
        venta.setFechaVenta(LocalDateTime.now());
        venta.setTotal(BigDecimal.ZERO);
        Venta ventaGuardada = ventaRepository.save(venta);

        BigDecimal subtotalProductos = BigDecimal.ZERO;
        for (ItemCheckoutRequest item : request.items()) {
            if (item.cantidad() == null || item.cantidad() <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
            }

            Producto producto = productoRepository.findById(item.idProducto())
                    .filter(actual -> "ACTIVO".equals(actual.getEstado()))
                    .orElseThrow(() -> new IllegalArgumentException("Producto no disponible"));

            if (producto.getStock() == null || producto.getStock() < item.cantidad()) {
                throw new IllegalArgumentException("Stock insuficiente para " + producto.getNombre());
            }

            DetalleVenta detalle = new DetalleVenta();
            detalle.setVenta(ventaGuardada);
            detalle.setProducto(producto);
            detalle.setCantidad(item.cantidad());
            // Precio con promoción vigente (si la hay); si no, precio normal
            detalle.setPrecioUnitario(promocionService.precioFinal(producto));
            detalle.calcularSubtotal();
            detalleVentaRepository.save(detalle);

            subtotalProductos = subtotalProductos.add(detalle.getSubtotal());
        }

        BigDecimal costoEnvio = request.costoEnvio() == null ? BigDecimal.ZERO : request.costoEnvio();
        ventaGuardada.setTotal(subtotalProductos.add(costoEnvio));
        ventaGuardada = ventaRepository.save(ventaGuardada);

        Envio envio = new Envio();
        envio.setVenta(ventaGuardada);
        envio.setDireccionEntrega(textoOValor(request.direccionEntrega(), cliente.getDireccion()));
        envio.setDistrito(textoOValor(request.distrito(), "Lima"));
        envio.setCostoEnvio(costoEnvio);
        envio.setEstadoEnvio("PREPARACION");
        envioRepository.save(envio);

        return ventaResponse(ventaGuardada);
    }

    @Transactional
    public Map<String, Object> checkoutConPago(String correoCliente, CheckoutRequest request) {
        VentaClienteResponse ventaResponse = checkout(correoCliente, request);

        Venta venta = ventaRepository.findById(ventaResponse.idVenta())
                .orElseThrow(() -> new IllegalArgumentException("Venta no encontrada"));

        return pagoService.crearPreferencia(venta);
    }

    public List<VentaClienteResponse> misCompras(String correoCliente) {
        Cliente cliente = clienteRepository.findByCorreo(correoCliente)
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));
        return ventaRepository.findByCliente_IdCliente(cliente.getIdCliente()).stream()
                .map(this::ventaResponse)
                .toList();
    }

    private Map<String, Object> sesionCliente(Cliente cliente, String correo) {
        String token = jwtService.generateToken(correo, "CLIENTE");
        String refreshToken = jwtService.generateRefreshToken(correo, "CLIENTE");
        return Map.of(
                "token", token,
                "refreshToken", refreshToken,
                "tipo", "Bearer",
                "cliente", cliente
        );
    }

    private VentaClienteResponse ventaResponse(Venta venta) {
        List<DetalleClienteResponse> detalles = detalleVentaRepository.findByVenta_IdVenta(venta.getIdVenta()).stream()
                .map(detalle -> new DetalleClienteResponse(
                        detalle.getProducto().getIdProducto(),
                        detalle.getProducto().getNombre(),
                        detalle.getCantidad(),
                        detalle.getPrecioUnitario(),
                        detalle.getSubtotal()))
                .toList();

        EnvioClienteResponse envio = envioRepository.findByVenta_IdVenta(venta.getIdVenta())
                .map(item -> new EnvioClienteResponse(
                        item.getDireccionEntrega(),
                        item.getDistrito(),
                        item.getCostoEnvio(),
                        item.getEstadoEnvio()))
                .orElse(null);

        return new VentaClienteResponse(
                venta.getIdVenta(),
                venta.getFechaVenta(),
                venta.getEstado(),
                venta.getTotal(),
                detalles,
                envio);
    }

    private String textoOValor(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback == null || fallback.isBlank() ? "Direccion por confirmar" : fallback;
        }
        return value;
    }

    public record RegistroClienteRequest(
            String nombres,
            String apellidos,
            String correo,
            String telefono,
            String direccion,
            String contrasena) {
    }

    public record LoginClienteRequest(String correo, String contrasena) {
    }

    public record CheckoutRequest(
            List<ItemCheckoutRequest> items,
            String direccionEntrega,
            String distrito,
            BigDecimal costoEnvio) {
    }

    public record ItemCheckoutRequest(Integer idProducto, Integer cantidad) {
    }

    public record ProductoTiendaResponse(
            Integer idProducto,
            String codigoSku,
            String nombre,
            String descripcion,
            BigDecimal precio,
            BigDecimal precioOriginal,
            BigDecimal descuento,
            Boolean enPromocion,
            String mensajeOferta,
            Integer stock,
            String marca,
            String imagen,
            String categoria,
            String imagenes) {
        static ProductoTiendaResponse from(Producto producto, Promocion promocion) {
            boolean hayPromo = promocion != null;
            BigDecimal precioFinal = hayPromo
                    ? PromocionService.aplicarDescuento(producto.getPrecio(), promocion.getPorcentaje())
                    : producto.getPrecio();
            return new ProductoTiendaResponse(
                    producto.getIdProducto(),
                    producto.getCodigoSku(),
                    producto.getNombre(),
                    producto.getDescripcion(),
                    precioFinal,
                    producto.getPrecio(),
                    hayPromo ? promocion.getPorcentaje() : null,
                    hayPromo,
                    hayPromo ? promocion.getMensaje() : null,
                    producto.getStock(),
                    producto.getMarca(),
                    producto.getImagen(),
                    producto.getCategoria() == null ? null : producto.getCategoria().getNombre(),
                    producto.getImagenes());
        }
    }

    public record VentaClienteResponse(
            Integer idVenta,
            LocalDateTime fechaVenta,
            String estado,
            BigDecimal total,
            List<DetalleClienteResponse> detalles,
            EnvioClienteResponse envio) {
    }

    public record DetalleClienteResponse(
            Integer idProducto,
            String producto,
            Integer cantidad,
            BigDecimal precioUnitario,
            BigDecimal subtotal) {
    }

    public record EnvioClienteResponse(
            String direccionEntrega,
            String distrito,
            BigDecimal costoEnvio,
            String estadoEnvio) {
    }
}
