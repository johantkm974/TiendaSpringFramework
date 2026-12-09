package com.example.demo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Promoción por producto o por categoría.
 * tipo = 'PRODUCTO' → idReferencia = id_producto
 * tipo = 'CATEGORIA' → idReferencia = id_categoria
 */
@Entity
@Table(name = "promociones")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Promocion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_promocion")
    private Integer idPromocion;

    @Column(name = "tipo", nullable = false, length = 20)
    private String tipo; // PRODUCTO | CATEGORIA

    @Column(name = "id_referencia", nullable = false)
    private Integer idReferencia;

    @Column(name = "nombre", length = 150)
    private String nombre; // ej: "Oferta Flash", "Liquidación GPU"

    @Column(name = "mensaje", length = 255)
    private String mensaje; // mensaje llamativo para el cliente

    @Column(name = "porcentaje", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentaje; // ej: 20.00 = -20%

    @Column(name = "fecha_inicio")
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDateTime fechaFin;

    @Column(nullable = false, length = 20)
    private String estado = "ACTIVO"; // ACTIVO | INACTIVO

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    @PrePersist
    protected void onCreate() {
        if (estado == null) {
            estado = "ACTIVO";
        }
        if (fechaRegistro == null) {
            fechaRegistro = LocalDateTime.now();
        }
    }

    /** ¿Está vigente ahora mismo? (fechas opcionales + estado) */
    public boolean isVigente() {
        if (!"ACTIVO".equals(estado)) {
            return false;
        }
        LocalDateTime ahora = LocalDateTime.now();
        if (fechaInicio != null && ahora.isBefore(fechaInicio)) {
            return false;
        }
        if (fechaFin != null && ahora.isAfter(fechaFin)) {
            return false;
        }
        return true;
    }
}
