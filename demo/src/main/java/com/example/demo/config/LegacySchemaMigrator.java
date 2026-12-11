package com.example.demo.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class LegacySchemaMigrator implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;

    public LegacySchemaMigrator(JdbcTemplate jdbcTemplate, DataSource dataSource) {
        this.jdbcTemplate = jdbcTemplate;
        this.dataSource = dataSource;
    }

    @Override
    public void run(String... args) throws Exception {
        if (!esMySql()) {
            return;
        }
        permitirNulosEnColumnasLegacyUsuarios();
        permitirNulosEnColumnasLegacyVentas();
        agregarColumnaGaleriaImagenes();
    }

    /* Galeria de imagenes del producto: varias URLs por producto */
    private void agregarColumnaGaleriaImagenes() {
        if (!existeColumna("productos", "imagenes")) {
            jdbcTemplate.execute("ALTER TABLE productos ADD COLUMN imagenes TEXT NULL");
        }
    }

    private void permitirNulosEnColumnasLegacyUsuarios() {
        if (existeColumna("usuarios", "correo")) {
            jdbcTemplate.execute("ALTER TABLE usuarios MODIFY correo VARCHAR(150) NULL");
        }
        if (existeColumna("usuarios", "contrasena")) {
            jdbcTemplate.execute("ALTER TABLE usuarios MODIFY contrasena VARCHAR(255) NULL");
        }
    }

    private void permitirNulosEnColumnasLegacyVentas() {
        if (existeColumna("ventas", "id_usuario")) {
            jdbcTemplate.execute("ALTER TABLE ventas MODIFY id_usuario INT NULL");
        }
    }

    private boolean esMySql() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            return metaData.getDatabaseProductName().toLowerCase().contains("mysql");
        }
    }

    private boolean existeColumna(String tabla, String columna) {
        String sql = """
                SELECT COUNT(*)
                FROM information_schema.columns
                WHERE table_schema = DATABASE()
                  AND table_name = ?
                  AND column_name = ?
                """;
        Integer total = jdbcTemplate.queryForObject(sql, Integer.class, tabla, columna);
        return total != null && total > 0;
    }
}
