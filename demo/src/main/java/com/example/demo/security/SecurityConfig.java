package com.example.demo.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/index.html", "/styles.css", "/app.js").permitAll()
                        .requestMatchers("/tienda", "/tienda.html", "/tienda.css", "/tienda.js").permitAll()
                        .requestMatchers("/inicio.html", "/nosotros.html", "/productos.html", "/contactanos.html", "/libro-reclamaciones.html", "/aviso-libro-reclamaciones.png", "/banner-nosotros-contacto.jpg").permitAll()
                        .requestMatchers("/base.css", "/client.css", "/client.js").permitAll()
                        .requestMatchers("/footer.js", "/whatsapp-float.js", "/whatsapp-float.css", "/product-modal.js").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/tienda/productos/**", "/api/tienda/productos-comprados", "/api/tienda/promociones", "/api/tienda/registro", "/api/tienda/login").permitAll()
                        .requestMatchers("/api/categorias/activas").permitAll()
                        .requestMatchers("/api/contenido/**").permitAll()
                        .requestMatchers("/api/pagos/webhook/**").permitAll()
                        .requestMatchers("/api/pagos/retorno").permitAll()
                        .requestMatchers("/api/tienda/pagos/**").permitAll()
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
