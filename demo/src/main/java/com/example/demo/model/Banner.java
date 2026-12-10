package com.example.demo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "banners")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Banner {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_banner")
    private Integer idBanner;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(length = 200)
    private String subtitulo;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "imagen_url", columnDefinition = "TEXT")
    private String imagenUrl;

    @Column(name = "color_fondo", length = 20)
    private String colorFondo;

    @Column(length = 255)
    private String enlace;

    @Column(nullable = false)
    private Integer orden = 0;

    @Column(nullable = false, length = 50)
    private String pagina = "home";

    @Column(nullable = false, length = 20)
    private String activo = "SI";

    @PrePersist
    protected void onCreate() {
        if (activo == null) activo = "SI";
        if (orden == null) orden = 0;
        if (pagina == null) pagina = "home";
    }
}
