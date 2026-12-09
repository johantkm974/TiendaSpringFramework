package com.example.demo.service;

import com.example.demo.model.Autenticacion;
import com.example.demo.repository.AutenticacionRepository;
import com.example.demo.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class AuthService {

    private final AutenticacionRepository autenticacionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            AutenticacionRepository autenticacionRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.autenticacionRepository = autenticacionRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public Map<String, Object> login(String correo, String contrasena) {
        Autenticacion autenticacion = autenticacionRepository.findByCorreo(correo)
                .orElseThrow(() -> new RuntimeException("Credenciales invalidas"));

        if (!passwordEncoder.matches(contrasena, autenticacion.getPasswordHash())) {
            throw new RuntimeException("Credenciales invalidas");
        }

        autenticacion.setUltimoAcceso(LocalDateTime.now());
        autenticacionRepository.save(autenticacion);

        String rol = autenticacion.getUsuario().getRol().getNombreRol();
        String token = jwtService.generateToken(autenticacion.getCorreo(), rol);
        String refreshToken = jwtService.generateRefreshToken(autenticacion.getCorreo(), rol);

        return Map.of(
                "token", token,
                "refreshToken", refreshToken,
                "tipo", "Bearer",
                "usuario", autenticacion.getUsuario(),
                "rol", rol
        );
    }

    public Map<String, Object> refresh(String refreshToken) {
        String correo = jwtService.extractSubject(refreshToken);
        Autenticacion autenticacion = autenticacionRepository.findByCorreo(correo)
                .orElseThrow(() -> new RuntimeException("Token invalido"));
        String rol = autenticacion.getUsuario().getRol().getNombreRol();
        return Map.of(
                "token", jwtService.generateToken(correo, rol),
                "tipo", "Bearer"
        );
    }
}
