package com.example.demo.service;

import com.example.demo.model.Banner;
import com.example.demo.model.ContenidoPagina;
import com.example.demo.repository.BannerRepository;
import com.example.demo.repository.ContenidoPaginaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ContenidoService {

    private final BannerRepository bannerRepository;
    private final ContenidoPaginaRepository contenidoPaginaRepository;

    public ContenidoService(BannerRepository bannerRepository, ContenidoPaginaRepository contenidoPaginaRepository) {
        this.bannerRepository = bannerRepository;
        this.contenidoPaginaRepository = contenidoPaginaRepository;
    }

    // Banners publicos (filtrados por pagina)
    public List<Banner> obtenerBannersActivos(String pagina) {
        return bannerRepository.findByPaginaAndActivo(pagina, "SI");
    }

    // Todos los banners (admin)
    public List<Banner> obtenerTodosBanners() {
        return bannerRepository.findByOrderByOrdenAsc();
    }

    public List<Banner> obtenerBannersPorPagina(String pagina) {
        return bannerRepository.findByPaginaOrderByOrdenAsc(pagina);
    }

    public Banner obtenerBannerPorId(Integer id) {
        return bannerRepository.findById(id).orElse(null);
    }

    public Banner crearBanner(Banner banner) {
        return bannerRepository.save(banner);
    }

    public Banner editarBanner(Integer id, Banner datos) {
        Banner banner = bannerRepository.findById(id).orElse(null);
        if (banner == null) return null;
        banner.setTitulo(datos.getTitulo());
        banner.setSubtitulo(datos.getSubtitulo());
        banner.setDescripcion(datos.getDescripcion());
        banner.setImagenUrl(datos.getImagenUrl());
        banner.setEnlace(datos.getEnlace());
        banner.setOrden(datos.getOrden());
        banner.setPagina(datos.getPagina());
        banner.setActivo(datos.getActivo());
        return bannerRepository.save(banner);
    }

    public void eliminarBanner(Integer id) {
        bannerRepository.deleteById(id);
    }

    // Contenido por vista
    public Map<String, String> obtenerContenidoVista(String vista) {
        List<ContenidoPagina> contenido = contenidoPaginaRepository.findByVistaAndActivo(vista, "SI");
        return contenido.stream()
                .collect(Collectors.toMap(ContenidoPagina::getClave, this::valorPublico));
    }

    public String obtenerContenidoClave(String vista, String clave) {
        return contenidoPaginaRepository.findByVistaAndClaveAndActivo(vista, clave, "SI")
                .map(this::valorPublico)
                .orElse("");
    }

    // El panel ofrece el campo "Imagen URL": si valor_texto esta vacio, se usa esa URL
    private String valorPublico(ContenidoPagina c) {
        if (c.getValorTexto() != null && !c.getValorTexto().isBlank()) {
            return c.getValorTexto();
        }
        return c.getImagenUrl() != null ? c.getImagenUrl() : "";
    }

    // Contenido admin
    public List<ContenidoPagina> obtenerContenidoPorVista(String vista) {
        return contenidoPaginaRepository.findByVista(vista);
    }

    public List<ContenidoPagina> obtenerTodoContenido() {
        return contenidoPaginaRepository.findAll();
    }

    public ContenidoPagina obtenerContenidoPorId(Integer id) {
        return contenidoPaginaRepository.findById(id).orElse(null);
    }

    public ContenidoPagina crearContenido(ContenidoPagina contenido) {
        return contenidoPaginaRepository.save(contenido);
    }

    public ContenidoPagina editarContenido(Integer id, ContenidoPagina datos) {
        ContenidoPagina contenido = contenidoPaginaRepository.findById(id).orElse(null);
        if (contenido == null) return null;
        contenido.setVista(datos.getVista());
        contenido.setClave(datos.getClave());
        contenido.setValorTexto(datos.getValorTexto());
        contenido.setImagenUrl(datos.getImagenUrl());
        contenido.setActivo(datos.getActivo());
        return contenidoPaginaRepository.save(contenido);
    }

    public void eliminarContenido(Integer id) {
        contenidoPaginaRepository.deleteById(id);
    }
}
