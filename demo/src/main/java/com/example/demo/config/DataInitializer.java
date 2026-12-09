package com.example.demo.config;

import com.example.demo.model.Categoria;
import com.example.demo.model.Autenticacion;
import com.example.demo.model.Banner;
import com.example.demo.model.Cliente;
import com.example.demo.model.ClienteAutenticacion;
import com.example.demo.model.ContenidoPagina;
import com.example.demo.model.DetalleVenta;
import com.example.demo.model.Envio;
import com.example.demo.model.Producto;
import com.example.demo.model.Rol;
import com.example.demo.model.Usuario;
import com.example.demo.model.Venta;
import com.example.demo.repository.AutenticacionRepository;
import com.example.demo.repository.BannerRepository;
import com.example.demo.repository.CategoriaRepository;
import com.example.demo.repository.ClienteAutenticacionRepository;
import com.example.demo.repository.ClienteRepository;
import com.example.demo.repository.ContenidoPaginaRepository;
import com.example.demo.repository.DetalleVentaRepository;
import com.example.demo.repository.EnvioRepository;
import com.example.demo.repository.ProductoRepository;
import com.example.demo.repository.RolRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.repository.VentaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final AutenticacionRepository autenticacionRepository;
    private final ClienteAutenticacionRepository clienteAutenticacionRepository;
    private final ClienteRepository clienteRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final VentaRepository ventaRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final EnvioRepository envioRepository;
    private final BannerRepository bannerRepository;
    private final ContenidoPaginaRepository contenidoPaginaRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    public DataInitializer(
            RolRepository rolRepository,
            UsuarioRepository usuarioRepository,
            AutenticacionRepository autenticacionRepository,
            ClienteAutenticacionRepository clienteAutenticacionRepository,
            ClienteRepository clienteRepository,
            CategoriaRepository categoriaRepository,
            ProductoRepository productoRepository,
            VentaRepository ventaRepository,
            DetalleVentaRepository detalleVentaRepository,
            EnvioRepository envioRepository,
            BannerRepository bannerRepository,
            ContenidoPaginaRepository contenidoPaginaRepository,
            PasswordEncoder passwordEncoder,
            JdbcTemplate jdbcTemplate) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.autenticacionRepository = autenticacionRepository;
        this.clienteAutenticacionRepository = clienteAutenticacionRepository;
        this.clienteRepository = clienteRepository;
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.ventaRepository = ventaRepository;
        this.detalleVentaRepository = detalleVentaRepository;
        this.envioRepository = envioRepository;
        this.bannerRepository = bannerRepository;
        this.contenidoPaginaRepository = contenidoPaginaRepository;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        Rol admin = obtenerOCrearRol("ADMIN");
        Rol vendedor = obtenerOCrearRol("VENDEDOR");
        corregirUsuariosConRolInexistente(vendedor);

        Usuario usuarioAdmin = obtenerOCrearUsuario(admin, "Admin", "Sistema", "admin@ventas.com", "999111222");
        Usuario usuarioVendedor = obtenerOCrearUsuario(vendedor, "Carla", "Vendedora", "vendedor@ventas.com", "988777666");
        Cliente clienteDemo = obtenerOCrearCliente("Luis", "Ramirez", "cliente@ventas.com", "987654321", "Av. Los Componentes 245");
        obtenerOCrearAccesoCliente(clienteDemo, "123456");

        Categoria tarjetas = obtenerOCrearCategoria("Tarjetas graficas", "GPUs para gaming, diseno y alto rendimiento.", "https://images.unsplash.com/photo-1591488320449-011701bb6704?auto=format&fit=crop&w=600&q=80", 1);
        Categoria procesadores = obtenerOCrearCategoria("Procesadores", "CPUs modernas para equipos de escritorio.", "https://images.unsplash.com/photo-1555618254-7f11e193e77f?auto=format&fit=crop&w=600&q=80", 2);
        Categoria almacenamiento = obtenerOCrearCategoria("Almacenamiento", "SSD y unidades de alta velocidad.", "https://images.unsplash.com/photo-1597872200969-2b65d56bd16b?auto=format&fit=crop&w=600&q=80", 3);
        Categoria perifericos = obtenerOCrearCategoria("Perifericos", "Teclados, mouse, audifonos y mas.", "https://images.unsplash.com/photo-1527814050087-3793815479db?auto=format&fit=crop&w=600&q=80", 4);
        Categoria componentes = obtenerOCrearCategoria("Componentes", "Motherboards, fuentes de poder y gabinetes.", "https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=600&q=80", 5);

        Producto rtx5070 = obtenerOCrearProducto(tarjetas, "RTX5070-001", "RTX 5070 Ti",
                "Tarjeta grafica NVIDIA para gaming en alta resolucion.", new BigDecimal("2899.90"), 12, "NVIDIA",
                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSCuupMwM5ABxf-UP0BhK8e2cpdctK25K5UDBTKdjFT3w&s=10");
        obtenerOCrearProducto(tarjetas, "RTX5060-001", "RTX 5060",
                "Tarjeta grafica NVIDIA para gaming 1080p.", new BigDecimal("1599.00"), 20, "NVIDIA",
                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSCuupMwM5ABxf-UP0BhK8e2cpdctK25K5UDBTKdjFT3w&s=10");
        obtenerOCrearProducto(tarjetas, "RTX4060-001", "RTX 4060",
                "Tarjeta grafica eficiente para gaming y creacion.", new BigDecimal("1299.00"), 25, "NVIDIA",
                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSCuupMwM5ABxf-UP0BhK8e2cpdctK25K5UDBTKdjFT3w&s=10");
        obtenerOCrearProducto(tarjetas, "RX7900-001", "RX 7900 XT",
                "Tarjeta grafica AMD de alto rendimiento.", new BigDecimal("2499.00"), 10, "AMD",
                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSCuupMwM5ABxf-UP0BhK8e2cpdctK25K5UDBTKdjFT3w&s=10");
        obtenerOCrearProducto(tarjetas, "RX7800-001", "RX 7800 XT",
                "Tarjeta grafica AMD para gaming 1440p.", new BigDecimal("1899.00"), 15, "AMD",
                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSCuupMwM5ABxf-UP0BhK8e2cpdctK25K5UDBTKdjFT3w&s=10");
        obtenerOCrearProducto(tarjetas, "RX7700-001", "RX 7700 XT",
                "Tarjeta grafica AMD para gaming 1080p.", new BigDecimal("1499.00"), 18, "AMD",
                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSCuupMwM5ABxf-UP0BhK8e2cpdctK25K5UDBTKdjFT3w&s=10");
        obtenerOCrearProducto(tarjetas, "ARC770-001", "Arc A770",
                "Tarjeta grafica Intel para gaming y creacion.", new BigDecimal("1199.00"), 12, "Intel",
                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSCuupMwM5ABxf-UP0BhK8e2cpdctK25K5UDBTKdjFT3w&s=10");
        obtenerOCrearProducto(tarjetas, "ARC580-001", "Arc A580",
                "Tarjeta grafica Intel para gaming 1080p.", new BigDecimal("899.00"), 16, "Intel",
                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSCuupMwM5ABxf-UP0BhK8e2cpdctK25K5UDBTKdjFT3w&s=10");
        obtenerOCrearProducto(tarjetas, "RTX3060-001", "RTX 3060 12GB",
                "Tarjeta grafica NVIDIA popular para gaming.", new BigDecimal("999.00"), 22, "NVIDIA",
                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSCuupMwM5ABxf-UP0BhK8e2cpdctK25K5UDBTKdjFT3w&s=10");
        obtenerOCrearProducto(tarjetas, "RX6600-001", "RX 6600 XT",
                "Tarjeta grafica AMD eficiente para gaming.", new BigDecimal("799.00"), 20, "AMD",
                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSCuupMwM5ABxf-UP0BhK8e2cpdctK25K5UDBTKdjFT3w&s=10");

        Producto ryzen9700 = obtenerOCrearProducto(procesadores, "RYZEN9700-001", "Ryzen 7 9700X",
                "Procesador de alto rendimiento para multitarea y juegos.", new BigDecimal("1399.00"), 18, "AMD",
                "https://images.unsplash.com/photo-1591799264318-7e6ef8ddb7ea?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(procesadores, "RYZEN7600-001", "Ryzen 5 7600X",
                "Procesador para gaming de gama media.", new BigDecimal("899.00"), 22, "AMD",
                "https://images.unsplash.com/photo-1591799264318-7e6ef8ddb7ea?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(procesadores, "RYZEN9900-001", "Ryzen 9 9900X",
                "Procesador de alta gama para creadores de contenido.", new BigDecimal("1999.00"), 10, "AMD",
                "https://images.unsplash.com/photo-1591799264318-7e6ef8ddb7ea?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(procesadores, "RYZEN5700-001", "Ryzen 7 5700X",
                "Procesador eficiente de gama media.", new BigDecimal("699.00"), 25, "AMD",
                "https://images.unsplash.com/photo-1591799264318-7e6ef8ddb7ea?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(procesadores, "INTEL14700-001", "Intel Core i7-14700K",
                "Procesador Intel de alto rendimiento.", new BigDecimal("1799.00"), 14, "Intel",
                "https://images.unsplash.com/photo-1591799264318-7e6ef8ddb7ea?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(procesadores, "INTEL14600-001", "Intel Core i5-14600K",
                "Procesador Intel para gaming y productividad.", new BigDecimal("1299.00"), 20, "Intel",
                "https://images.unsplash.com/photo-1591799264318-7e6ef8ddb7ea?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(procesadores, "INTEL14900-001", "Intel Core i9-14900K",
                "Procesador Intel de gama mas alta.", new BigDecimal("2599.00"), 8, "Intel",
                "https://images.unsplash.com/photo-1591799264318-7e6ef8ddb7ea?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(procesadores, "INTEL13600-001", "Intel Core i5-13600K",
                "Procesador Intel anterior generacion.", new BigDecimal("999.00"), 18, "Intel",
                "https://images.unsplash.com/photo-1591799264318-7e6ef8ddb7ea?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(procesadores, "RYZEN5600-001", "Ryzen 5 5600X",
                "Procesador AMD popular para gaming.", new BigDecimal("599.00"), 30, "AMD",
                "https://images.unsplash.com/photo-1591799264318-7e6ef8ddb7ea?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(procesadores, "INTEL12400-001", "Intel Core i5-12400F",
                "Procesador Intel economico para gaming.", new BigDecimal("499.00"), 28, "Intel",
                "https://images.unsplash.com/photo-1591799264318-7e6ef8ddb7ea?auto=format&fit=crop&w=900&q=80");

        Producto ssd2tb = obtenerOCrearProducto(almacenamiento, "SSD2TB-001", "SSD NVMe 2TB",
                "Unidad NVMe para cargas rapidas y almacenamiento confiable.", new BigDecimal("499.90"), 30, "Kingston",
                "https://images.unsplash.com/photo-1611174774975-ac13fd4dd3b2?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(almacenamiento, "SSD1TB-001", "SSD NVMe 1TB",
                "Unidad NVMe para carga rapida.", new BigDecimal("299.90"), 40, "Kingston",
                "https://images.unsplash.com/photo-1611174774975-ac13fd4dd3b2?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(almacenamiento, "SSD500-001", "SSD NVMe 500GB",
                "Unidad NVMe economica.", new BigDecimal("149.90"), 50, "Samsung",
                "https://images.unsplash.com/photo-1611174774975-ac13fd4dd3b2?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(almacenamiento, "HDD4TB-001", "HDD 4TB",
                "Disco duro mecanico de alta capacidad.", new BigDecimal("399.90"), 20, "Seagate",
                "https://images.unsplash.com/photo-1611174774975-ac13fd4dd3b2?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(almacenamiento, "HDD2TB-001", "HDD 2TB",
                "Disco duro mecanico.", new BigDecimal("249.90"), 25, "Western Digital",
                "https://images.unsplash.com/photo-1611174774975-ac13fd4dd3b2?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(almacenamiento, "SSD4TB-001", "SSD SATA 4TB",
                "Unidad SSD de alta capacidad SATA.", new BigDecimal("799.90"), 15, "Samsung",
                "https://images.unsplash.com/photo-1611174774975-ac13fd4dd3b2?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(almacenamiento, "SSD2TBQ-001", "SSD NVMe 2TB QLC",
                "Unidad NVMe QLC economica.", new BigDecimal("349.90"), 28, "Crucial",
                "https://images.unsplash.com/photo-1611174774975-ac13fd4dd3b2?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(almacenamiento, "SSD1TBS-001", "SSD SATA 1TB",
                "Unidad SSD SATA economica.", new BigDecimal("179.90"), 35, "Kingston",
                "https://images.unsplash.com/photo-1611174774975-ac13fd4dd3b2?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(almacenamiento, "SSD8TB-001", "SSD NVMe 8TB",
                "Unidad NVMe de maxima capacidad.", new BigDecimal("1499.90"), 8, "Samsung",
                "https://images.unsplash.com/photo-1611174774975-ac13fd4dd3b2?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(almacenamiento, "HDD8TB-001", "HDD 8TB",
                "Disco duro de alta capacidad para servidores.", new BigDecimal("699.90"), 12, "Seagate",
                "https://images.unsplash.com/photo-1611174774975-ac13fd4dd3b2?auto=format&fit=crop&w=900&q=80");

        obtenerOCrearProducto(perifericos, "TECL001", "Teclado Mecanico RGB",
                "Teclado mecanico switches Cherry MX.", new BigDecimal("299.90"), 30, "Logitech",
                "https://images.unsplash.com/photo-1541140532154-b024d705b90a?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(perifericos, "MOUS001", "Mouse Gamer 16000 DPI",
                "Mouse optico de alta precision.", new BigDecimal("199.90"), 35, "Razer",
                "https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(perifericos, "AUDI001", "Audifonos Gamer 7.1",
                "Audifonos con sonido envolvente.", new BigDecimal("399.90"), 20, "HyperX",
                "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(perifericos, "MONI001", "Monitor 27\" 165Hz",
                "Monitor IPS gaming 2K.", new BigDecimal("1499.90"), 15, "LG",
                "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(perifericos, "MONI002", "Monitor 24\" 144Hz",
                "Monitor IPS gaming Full HD.", new BigDecimal("899.90"), 22, "AOC",
                "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(perifericos, "CAM001", "Webcam 1080p",
                "Camara web full HD para streaming.", new BigDecimal("299.90"), 18, "Logitech",
                "https://images.unsplash.com/photo-1587826080692-f439cd0b70da?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(perifericos, "PAD001", "Mousepad XL RGB",
                "Alfombrilla gamer RGB grande.", new BigDecimal("149.90"), 25, "Corsair",
                "https://images.unsplash.com/photo-1616353071855-2c043d73a87e?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(perifericos, "SILL001", "Silla Gamer Ergonomica",
                "Silla gamer con soporte lumbar.", new BigDecimal("999.90"), 10, "SecretLab",
                "https://images.unsplash.com/photo-1580480055273-228ff5388ef8?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(perifericos, "PARL001", "Parlantes 2.1",
                "Sistema de parlantes con subwoofer.", new BigDecimal("249.90"), 20, "Logitech",
                "https://images.unsplash.com/photo-1545454675-3531b543be5d?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(perifericos, "MICR001", "Microfono USB",
                "Microfono cardiide para streaming.", new BigDecimal("349.90"), 16, "Blue",
                "https://images.unsplash.com/photo-1590602847861-f357a9332bbc?auto=format&fit=crop&w=900&q=80");

        obtenerOCrearProducto(componentes, "MOTH001", "Motherboard B650",
                "Motherboard AMD B650 ATX.", new BigDecimal("799.90"), 15, "ASUS",
                "https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(componentes, "MOTH002", "Motherboard Z790",
                "Motherboard Intel Z790 ATX.", new BigDecimal("1099.90"), 12, "MSI",
                "https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(componentes, "FUEN001", "Fuente 850W 80+ Gold",
                "Fuente de poder modular.", new BigDecimal("499.90"), 20, "Corsair",
                "https://images.unsplash.com/photo-1587202372775-e229f172b9d7?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(componentes, "FUEN002", "Fuente 650W 80+ Bronze",
                "Fuente de poder no modular.", new BigDecimal("299.90"), 25, "EVGA",
                "https://images.unsplash.com/photo-1587202372775-e229f172b9d7?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(componentes, "GABI001", "Gabinete ATX",
                "Gabinete con panel de vidrio templado.", new BigDecimal("399.90"), 18, "NZXT",
                "https://images.unsplash.com/photo-1587202372634-32775bdf2bb8?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(componentes, "GABI002", "Gabinete Mini ITX",
                "Gabinete compacto para builds pequenos.", new BigDecimal("299.90"), 14, "Fractal",
                "https://images.unsplash.com/photo-1587202372634-32775bdf2bb8?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(componentes, "COOL001", "Cooler CPU 240mm",
                "Refrigeracion liquida AIO 240mm.", new BigDecimal("499.90"), 16, "NZXT",
                "https://images.unsplash.com/photo-1587202372553-60f7b5c4c17e?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(componentes, "COOL002", "Cooler CPU Torre",
                "Cooler por aire de alto rendimiento.", new BigDecimal("199.90"), 22, "Noctua",
                "https://images.unsplash.com/photo-1587202372553-60f7b5c4c17e?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(componentes, "RAM001", "RAM DDR5 32GB",
                "Kit de memoria DDR5 32GB 5600MHz.", new BigDecimal("499.90"), 20, "Corsair",
                "https://images.unsplash.com/photo-1562979314-bee7453e911c?auto=format&fit=crop&w=900&q=80");
        obtenerOCrearProducto(componentes, "RAM002", "RAM DDR4 16GB",
                "Kit de memoria DDR4 16GB 3200MHz.", new BigDecimal("199.90"), 30, "Kingston",
                "https://images.unsplash.com/photo-1562979314-bee7453e911c?auto=format&fit=crop&w=900&q=80");

        if (ventaRepository.count() == 0) {
            Venta venta = new Venta();
            venta.setCliente(clienteDemo);
            venta.setVendedor(usuarioVendedor);
            venta.setFechaVenta(LocalDateTime.now());
            venta.setEstado("PAGADA");
            venta.setTotal(new BigDecimal("5799.80"));
            venta = ventaRepository.save(venta);

            DetalleVenta detalle = new DetalleVenta();
            detalle.setVenta(venta);
            detalle.setProducto(rtx5070);
            detalle.setCantidad(2);
            detalle.setPrecioUnitario(rtx5070.getPrecio());
            detalle.calcularSubtotal();
            detalleVentaRepository.save(detalle);

            Envio envio = new Envio();
            envio.setVenta(venta);
            envio.setDireccionEntrega("Av. Los Componentes 245");
            envio.setDistrito("Lima");
            envio.setCostoEnvio(new BigDecimal("25.00"));
            envio.setEstadoEnvio("PREPARACION");
            envioRepository.save(envio);
        }

        autenticacionRepository.findByUsuario_IdUsuario(usuarioAdmin.getIdUsuario());

        inicializarBanners();
        inicializarContenido();
    }

    private void inicializarBanners() {
        if (bannerRepository.count() > 0) return;

        Banner b1 = new Banner();
        b1.setTitulo("Ofertas de temporada");
        b1.setSubtitulo("Tarjetas Graficas de ultima generacion");
        b1.setDescripcion("Descubre las mejores GPU para gaming y diseno profesional con precios imbatibles.");
        b1.setImagenUrl("https://images.unsplash.com/photo-1591488320449-011701bb6704?auto=format&fit=crop&w=1400&q=80");
        b1.setEnlace("productos.html");
        b1.setOrden(1);
        b1.setPagina("home");
        b1.setActivo("SI");
        bannerRepository.save(b1);

        Banner b2 = new Banner();
        b2.setTitulo("Nuevo");
        b2.setSubtitulo("Componentes para tu PC gaming");
        b2.setDescripcion("Procesadores, memorias y todo lo que necesitas para armar tu equipo ideal.");
        b2.setImagenUrl("https://images.unsplash.com/photo-1593642632559-0c6d3fc62b89?auto=format&fit=crop&w=1400&q=80");
        b2.setEnlace("productos.html");
        b2.setOrden(2);
        b2.setPagina("home");
        b2.setActivo("SI");
        bannerRepository.save(b2);

        Banner b3 = new Banner();
        b3.setTitulo("Envio gratis");
        b3.setSubtitulo("Tecnologia a tu puerta");
        b3.setDescripcion("Recibe tus pedidos en todo el pais con envio seguro y garantizado.");
        b3.setImagenUrl("https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=1400&q=80");
        b3.setEnlace("contactanos.html");
        b3.setOrden(3);
        b3.setPagina("home");
        b3.setActivo("SI");
        bannerRepository.save(b3);

        Banner b4 = new Banner();
        b4.setTitulo("Compra online");
        b4.setSubtitulo("Componentes listos para tu siguiente equipo");
        b4.setDescripcion("Catalogo activo, carrito mejorado con persistencia y checkout conectado al backend de ventas.");
        b4.setImagenUrl("https://images.unsplash.com/photo-1591488320449-011701bb6704?auto=format&fit=crop&w=1400&q=80");
        b4.setEnlace("#catalogo");
        b4.setOrden(1);
        b4.setPagina("tienda");
        b4.setActivo("SI");
        bannerRepository.save(b4);
    }

    private void inicializarContenido() {
        if (contenidoPaginaRepository.count() > 0) return;

        crearContenido("home", "titulo_principal", "Bienvenido a SV Electronicos", null);
        crearContenido("home", "subtitulo_principal", "Tu tienda de confianza para componentes electronicos", null);
        crearContenido("home", "texto_boton_catalogo", "Ver catalogo", null);
        crearContenido("home", "seccion_destacados_titulo", "Productos Destacados", null);
        crearContenido("home", "seccion_destacados_subtitulo", "Los componentes mas populares de nuestro catalogo", null);
        crearContenido("home", "seccion_razones_titulo", "Por que elegirnos?", null);
        crearContenido("home", "seccion_razones_subtitulo", "Somos tu mejor opcion en componentes electronicos", null);

        crearContenido("login", "titulo", "Iniciar Sesion", null);
        crearContenido("login", "subtitulo", "Accede a tu cuenta para realizar compras", null);
        crearContenido("login", "texto_boton", "Iniciar sesion", null);

        crearContenido("productos", "titulo", "Nuestros Productos", null);
        crearContenido("productos", "subtitulo", "Explora todo nuestro catalogo de componentes", null);
        crearContenido("productos", "texto_boton_comprar", "Comprar", null);

        crearContenido("nosotros", "titulo", "Sobre Nosotros", null);
        crearContenido("nosotros", "subtitulo", "Somos una empresa peruana dedicada a la venta de componentes electronicos y tecnologicos de alta calidad. Desde nuestros inicios, nos hemos comprometido a ofrecer los mejores productos al mejor precio, con un servicio al cliente excepcional.", null);
        crearContenido("nosotros", "seccion_historia_titulo", "Nuestra Historia", null);
        crearContenido("nosotros", "mision", "Ofrecer los mejores componentes electronicos con garantia y soporte.", null);
        crearContenido("nosotros", "vision", "Ser la tienda de referencia en tecnologia en Peru.", null);
        crearContenido("nosotros", "valores_titulo", "Valores", null);
        crearContenido("nosotros", "valores_texto", "Integridad, excelencia, innovacion y compromiso. Estos son los pilares que guian cada una de nuestras acciones y decisiones.", null);

        crearContenido("contactanos", "titulo", "Contactanos", null);
        crearContenido("contactanos", "subtitulo", "Estamos aqui para ayudarte", null);
        crearContenido("contactanos", "telefono", "+51 999 888 777", null);
        crearContenido("contactanos", "correo", "ventas@svelectronicos.com", null);
        crearContenido("contactanos", "direccion", "Av. Tecnologica 1234, San Isidro", null);
        crearContenido("contactanos", "whatsapp", "51999888777", null);
        crearContenido("contactanos", "whatsapp_mensaje", "Hola, quiero informacion de un producto", null);
        crearContenido("contactanos", "facebook", "https://facebook.com/svelectronicos", null);
        crearContenido("contactanos", "tiktok", "https://tiktok.com/@svelectronicos", null);
        crearContenido("contactanos", "instagram", "https://instagram.com/svelectronicos", null);

        crearContenido("tienda", "titulo_principal", "Componentes listos para tu siguiente equipo", null);
        crearContenido("tienda", "subtitulo_principal", "Catalogo activo, carrito mejorado con persistencia y checkout conectado al backend de ventas.", null);
        crearContenido("tienda", "eyebrow", "Compra online", null);
        crearContenido("tienda", "texto_boton", "VER CATALOGO", null);

        crearContenido("footer", "marca_texto", "Tu tienda de confianza para componentes electronicos. Ofrecemos los mejores productos con garantia y soporte.", null);
        crearContenido("footer", "telefono", "+51 999 888 777", null);
        crearContenido("footer", "correo", "ventas@svelectronicos.com", null);
        crearContenido("footer", "direccion", "Lima, Peru", null);
        crearContenido("footer", "facebook", "https://facebook.com/svelectronicos", null);
        crearContenido("footer", "tiktok", "https://tiktok.com/@svelectronicos", null);
        crearContenido("footer", "instagram", "https://instagram.com/svelectronicos", null);
    }

    private void crearContenido(String vista, String clave, String valorTexto, String imagenUrl) {
        ContenidoPagina contenido = new ContenidoPagina();
        contenido.setVista(vista);
        contenido.setClave(clave);
        contenido.setValorTexto(valorTexto);
        contenido.setImagenUrl(imagenUrl);
        contenido.setActivo("SI");
        contenidoPaginaRepository.save(contenido);
    }

    private Rol obtenerOCrearRol(String nombreRol) {
        return rolRepository.findByNombreRol(nombreRol)
                .orElseGet(() -> rolRepository.save(new Rol(null, nombreRol)));
    }

    private void corregirUsuariosConRolInexistente(Rol rolPorDefecto) {
        jdbcTemplate.update("""
                UPDATE usuarios
                SET id_rol = ?
                WHERE NOT EXISTS (
                    SELECT 1
                    FROM roles
                    WHERE roles.id_rol = usuarios.id_rol
                )
                """, rolPorDefecto.getIdRol());
    }

    private Usuario obtenerOCrearUsuario(Rol rol, String nombres, String apellidos, String correo, String telefono) {
        return autenticacionRepository.findByCorreo(correo)
                .map(Autenticacion::getUsuario)
                .orElseGet(() -> crearUsuario(rol, nombres, apellidos, correo, telefono));
    }

    private Usuario crearUsuario(Rol rol, String nombres, String apellidos, String correo, String telefono) {
        Usuario usuario = new Usuario();
        usuario.setRol(rol);
        usuario.setNombres(nombres);
        usuario.setApellidos(apellidos);
        usuario.setTelefono(telefono);
        usuario.setEstado("ACTIVO");
        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        Autenticacion autenticacion = new Autenticacion();
        autenticacion.setUsuario(usuarioGuardado);
        autenticacion.setCorreo(correo);
        autenticacion.setPasswordHash(passwordEncoder.encode("123456"));
        autenticacionRepository.save(autenticacion);
        return usuarioGuardado;
    }

    private Cliente obtenerOCrearCliente(String nombres, String apellidos, String correo, String telefono, String direccion) {
        return clienteRepository.findByCorreo(correo)
                .orElseGet(() -> {
                    Cliente cliente = new Cliente();
                    cliente.setNombres(nombres);
                    cliente.setApellidos(apellidos);
                    cliente.setCorreo(correo);
                    cliente.setTelefono(telefono);
                    cliente.setDireccion(direccion);
                    cliente.setEstado("ACTIVO");
                    return clienteRepository.save(cliente);
                });
    }

    private ClienteAutenticacion obtenerOCrearAccesoCliente(Cliente cliente, String contrasena) {
        return clienteAutenticacionRepository.findByCliente_IdCliente(cliente.getIdCliente())
                .orElseGet(() -> {
                    ClienteAutenticacion autenticacion = new ClienteAutenticacion();
                    autenticacion.setCliente(cliente);
                    autenticacion.setCorreo(cliente.getCorreo());
                    autenticacion.setPasswordHash(passwordEncoder.encode(contrasena));
                    return clienteAutenticacionRepository.save(autenticacion);
                });
    }

    private Categoria obtenerOCrearCategoria(String nombre, String descripcion, String imagenUrl, Integer orden) {
        List<Categoria> categorias = categoriaRepository.findAll();
        return categorias.stream()
                .filter(categoria -> categoria.getNombre().equalsIgnoreCase(nombre))
                .findFirst()
                .orElseGet(() -> {
                    Categoria categoria = new Categoria();
                    categoria.setNombre(nombre);
                    categoria.setDescripcion(descripcion);
                    categoria.setImagenUrl(imagenUrl);
                    categoria.setOrden(orden);
                    categoria.setEstado("ACTIVO");
                    return categoriaRepository.save(categoria);
                });
    }

    private Producto obtenerOCrearProducto(
            Categoria categoria,
            String codigoSku,
            String nombre,
            String descripcion,
            BigDecimal precio,
            Integer stock,
            String marca,
            String imagen) {
        return productoRepository.findByCodigoSku(codigoSku)
                .orElseGet(() -> {
                    Producto producto = new Producto();
                    producto.setCategoria(categoria);
                    producto.setCodigoSku(codigoSku);
                    producto.setNombre(nombre);
                    producto.setDescripcion(descripcion);
                    producto.setPrecio(precio);
                    producto.setStock(stock);
                    producto.setMarca(marca);
                    producto.setImagen(imagen);
                    producto.setEstado("ACTIVO");
                    return productoRepository.save(producto);
                });
    }
}
