package com.example.demo.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

@Service
public class JwtService {

    private final String secret;
    private final long expirationSeconds;
    private final long refreshExpirationSeconds;
    private final ObjectMapper objectMapper;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-minutes}") long expirationMinutes,
            @Value("${app.jwt.refresh-expiration-minutes}") long refreshExpirationMinutes,
            ObjectMapper objectMapper) {
        this.secret = secret;
        this.expirationSeconds = expirationMinutes * 60;
        this.refreshExpirationSeconds = refreshExpirationMinutes * 60;
        this.objectMapper = objectMapper;
    }

    public String generateToken(String subject, String rol) {
        return generate(subject, rol, expirationSeconds);
    }

    public String generateRefreshToken(String subject, String rol) {
        return generate(subject, rol, refreshExpirationSeconds);
    }

    public String extractSubject(String token) {
        return claims(token).get("sub").toString();
    }

    public String extractRole(String token) {
        return claims(token).get("role").toString();
    }

    public boolean isValid(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                return false;
            }
            String signature = sign(parts[0] + "." + parts[1]);
            Number exp = (Number) claims(token).get("exp");
            return signature.equals(parts[2]) && Instant.now().getEpochSecond() < exp.longValue();
        } catch (Exception ex) {
            return false;
        }
    }

    private String generate(String subject, String rol, long seconds) {
        try {
            String header = encode(objectMapper.writeValueAsString(Map.of("alg", "HS256", "typ", "JWT")));
            String payload = encode(objectMapper.writeValueAsString(Map.of(
                    "sub", subject,
                    "role", rol,
                    "exp", Instant.now().plusSeconds(seconds).getEpochSecond()
            )));
            String unsigned = header + "." + payload;
            return unsigned + "." + sign(unsigned);
        } catch (Exception ex) {
            throw new RuntimeException("No se pudo generar el token", ex);
        }
    }

    private Map<String, Object> claims(String token) {
        try {
            String payload = token.split("\\.")[1];
            String json = new String(Base64.getUrlDecoder().decode(payload), StandardCharsets.UTF_8);
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception ex) {
            throw new RuntimeException("Token invalido", ex);
        }
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new RuntimeException("No se pudo firmar el token", ex);
        }
    }

    private String encode(String value) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }
}
