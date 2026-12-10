package com.example.demo.controller;

import com.example.demo.model.Banner;
import com.example.demo.service.ContenidoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Renderizado en servidor (SSR): el HTML sale de Spring Boot ya con los
 * valores de la base de datos, sin esperar al JavaScript del navegador.
 * El JS de las paginas se conserva y al ejecutarse vuelve a escribir los
 * mismos valores (sin parpadeo visible).
 */
@Controller
public class PageController {

    private final ContenidoService contenidoService;

    public PageController(ContenidoService contenidoService) {
        this.contenidoService = contenidoService;
    }

    @GetMapping("/inicio.html")
    public String inicio(Model model) {
        model.addAttribute("c", contenidoConDefectos("home", defaultsHome()));
        model.addAttribute("slides", slides("home"));
        model.addAttribute("pie", pie());
        return "inicio.html";
    }

    @GetMapping("/nosotros.html")
    public String nosotros(Model model) {
        Map<String, String> c = contenidoConDefectos("nosotros", defaultsNosotros());
        model.addAttribute("c", c);
        model.addAttribute("heroStyle", heroStyle(c));
        model.addAttribute("pie", pie());
        return "nosotros.html";
    }

    @GetMapping("/contactanos.html")
    public String contactanos(Model model) {
        Map<String, String> c = contenidoConDefectos("contactanos", defaultsContactanos());
        model.addAttribute("c", c);
        model.addAttribute("heroStyle", heroStyle(c));
        model.addAttribute("pie", pie());

        String wa = c.getOrDefault("whatsapp", "");
        if (wa != null && !wa.isBlank()) {
            String msg = c.getOrDefault("whatsapp_mensaje", "Hola, quiero informacion de un producto");
            model.addAttribute("whatsappUrl",
                    "https://wa.me/" + wa.trim() + "?text=" + java.net.URLEncoder.encode(msg, java.nio.charset.StandardCharsets.UTF_8));
        }
        return "contactanos.html";
    }

    @GetMapping("/tienda.html")
    public String tienda(Model model) {
        Map<String, String> c = contenidoConDefectos("tienda", defaultsTienda());
        model.addAttribute("pie", pie());

        // Espejo de tienda.js: el banner de la pagina (si existe) gana
        // sobre el contenido de la BD en textos e imagen del hero.
        List<Map<String, String>> slides = slides("tienda");
        if (!slides.isEmpty()) {
            Map<String, String> b = slides.get(0);
            if (!esVacio(b.get("titulo"))) c.put("eyebrow", b.get("titulo"));
            if (!esVacio(b.get("subtitulo"))) c.put("titulo_principal", b.get("subtitulo"));
            if (!esVacio(b.get("descripcion"))) c.put("subtitulo_principal", b.get("descripcion"));
        }
        model.addAttribute("c", c);

        String heroTienda = "";
        if (!slides.isEmpty()) {
            Map<String, String> b = slides.get(0);
            if (!esVacio(b.get("imagenUrl"))) {
                heroTienda = "background-image: url('" + b.get("imagenUrl") + "'); background-size: cover; background-position: center; background-repeat: no-repeat;";
            } else if (!esVacio(b.get("colorFondo"))) {
                heroTienda = "background-image: none; background-color: " + b.get("colorFondo") + ";";
            }
        }
        if (heroTienda.isEmpty()) {
            String img = c.get("imagen_fondo");
            if (!esVacio(img)) {
                heroTienda = "background-image: url('" + img + "'); background-size: cover; background-position: center; background-repeat: no-repeat;";
            }
        }
        model.addAttribute("heroTienda", heroTienda);
        return "tienda.html";
    }

    private boolean esVacio(String s) {
        return s == null || s.isBlank();
    }

    // ── helpers ──

    private Map<String, String> contenido(String vista) {
        Map<String, String> c = contenidoService.obtenerContenidoVista(vista);
        return c == null ? new HashMap<>() : c;
    }

    /** Valores por defecto del HTML + lo que haya en la BD (la BD gana). */
    private Map<String, String> contenidoConDefectos(String vista, Map<String, String> defectos) {
        Map<String, String> c = new HashMap<>(defectos);
        contenido(vista).forEach((k, v) -> {
            if (v != null && !v.isBlank()) {
                c.put(k, v);
            }
        });
        return c;
    }

    private Map<String, String> pie() {
        Map<String, String> defectos = new HashMap<>();
        defectos.put("marca_texto", "Tu tienda de confianza para componentes electrónicos. Ofrecemos los mejores productos con garantía y soporte.");
        defectos.put("telefono", "+51 999 888 777");
        defectos.put("correo", "ventas@svelectronicos.com");
        defectos.put("direccion", "Lima, Perú");
        return contenidoConDefectos("footer", defectos);
    }

    private String heroStyle(Map<String, String> c) {
        String img = c.get("imagen_fondo");
        if (img == null || img.isBlank()) {
            img = "banner-nosotros-contacto.jpg";
        }
        return "max-width: 100%; min-height: 380px; display: flex; align-items: center; "
                + "background: linear-gradient(rgba(8,16,13,0.62), rgba(8,16,13,0.62)), url('" + img + "') center/cover no-repeat; "
                + "background-size: cover; background-position: center; background-repeat: no-repeat; "
                + "padding: 80px 5vw; text-align: center; color: #fff;";
    }

    private List<Map<String, String>> slides(String pagina) {
        List<Banner> banners = contenidoService.obtenerBannersActivos(pagina);
        List<Map<String, String>> out = new ArrayList<>();
        if (banners == null) {
            return out;
        }
        for (Banner b : banners) {
            Map<String, String> m = new HashMap<>();
            StringBuilder style = new StringBuilder();
            if (b.getImagenUrl() != null && !b.getImagenUrl().isBlank()) {
                style.append("background-image: url('").append(b.getImagenUrl()).append("')");
            } else if (b.getColorFondo() != null && !b.getColorFondo().isBlank()) {
                style.append("background-color: ").append(b.getColorFondo());
            }
            m.put("style", style.toString());
            m.put("imagenUrl", b.getImagenUrl() == null ? "" : b.getImagenUrl());
            m.put("titulo", b.getTitulo() == null ? "" : b.getTitulo());
            m.put("subtitulo", b.getSubtitulo() == null ? "" : b.getSubtitulo());
            m.put("descripcion", b.getDescripcion() == null ? "" : b.getDescripcion());
            m.put("enlace", b.getEnlace() == null ? "" : b.getEnlace());
            out.add(m);
        }
        return out;
    }

    private Map<String, String> defaultsHome() {
        Map<String, String> d = new HashMap<>();
        d.put("seccion_razones_titulo", "¿Por qué elegirnos?");
        d.put("seccion_razones_subtitulo", "Somos tu mejor opción en componentes electrónicos");
        return d;
    }

    private Map<String, String> defaultsNosotros() {
        Map<String, String> d = new HashMap<>();
        d.put("titulo", "Sobre Nosotros");
        d.put("subtitulo", "Somos una empresa peruana dedicada a la venta de componentes electrónicos y tecnológicos de alta calidad. Desde nuestros inicios, nos hemos comprometido a ofrecer los mejores productos al mejor precio, con un servicio al cliente excepcional.");
        d.put("seccion_historia_titulo", "Nuestra Historia");
        d.put("mision", "proveer componentes electrónicos de última generación a precios competitivos, brindando asesoría personalizada y garantizando la satisfacción de nuestros clientes en cada compra.");
        d.put("vision", "Ser la tienda de referencia en tecnología y componentes electrónicos en Perú, reconocida por nuestra calidad, innovación y compromiso con el cliente.");
        d.put("valores_titulo", "Valores");
        d.put("valores_texto", "Integridad, excelencia, innovación y compromiso. Estos son los pilares que guían cada una de nuestras acciones y decisiones.");
        d.put("imagen_fondo", "banner-nosotros-contacto.jpg");
        return d;
    }

    private Map<String, String> defaultsContactanos() {
        Map<String, String> d = new HashMap<>();
        d.put("titulo", "Contáctanos");
        d.put("subtitulo", "¿Tienes alguna pregunta o necesitas asesoría? Estamos aquí para ayudarte. Escríbenos o llámanos y te responderemos lo antes posible.");
        d.put("telefono", "+51 999 888 777");
        d.put("correo", "ventas@svelectronicos.com");
        d.put("direccion", "Av. Tecnológica 1234, San Isidro");
        d.put("facebook", "#");
        d.put("instagram", "#");
        d.put("tiktok", "#");
        d.put("whatsapp", "");
        d.put("whatsapp_mensaje", "");
        d.put("imagen_fondo", "banner-nosotros-contacto.jpg");
        return d;
    }

    private Map<String, String> defaultsTienda() {
        Map<String, String> d = new HashMap<>();
        d.put("eyebrow", "Compra online");
        d.put("titulo_principal", "Componentes listos para tu siguiente equipo");
        d.put("subtitulo_principal", "Catalogo activo, carrito mejorado con persistencia y checkout conectado al backend de ventas.");
        d.put("texto_boton", "VER CATALOGO");
        return d;
    }
}
