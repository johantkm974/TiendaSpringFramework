package com.example.demo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "contenido_pagina", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"vista", "clave"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContenidoPagina {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_contenido")
    private Integer idContenido;

    @Column(nullable = false, length = 50)
    private String vista;

    @Column(nullable = false, length = 100)
    private String clave;

    @Column(name = "valor_texto", columnDefinition = "TEXT")
    private String valorTexto;

    @Column(name = "imagen_url", columnDefinition = "TEXT")
    private String imagenUrl;

    @Column(nullable = false, length = 20)
    private String activo = "SI";

    @PrePersist
    protected void onCreate() {
        if (activo == null) activo = "SI";
    }
}
