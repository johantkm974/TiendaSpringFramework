package com.example.demo.service;

import com.example.demo.model.DetalleVenta;
import com.example.demo.model.Pago;
import com.example.demo.model.Producto;
import com.example.demo.model.Venta;
import com.example.demo.repository.DetalleVentaRepository;
import com.example.demo.repository.PagoRepository;
import com.example.demo.repository.ProductoRepository;
import com.example.demo.repository.VentaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PagoService {

    private static final Logger log = LoggerFactory.getLogger(PagoService.class);
    private static final String MP_API_URL = "https://api.mercadopago.com";

    private final PagoRepository pagoRepository;
    private final VentaRepository ventaRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final ProductoRepository productoRepository;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${mercadopago.access.token:}")
    private String mpAccessToken;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public PagoService(PagoRepository pagoRepository, VentaRepository ventaRepository,
                       DetalleVentaRepository detalleVentaRepository, ProductoRepository productoRepository) {
        this.pagoRepository = pagoRepository;
        this.ventaRepository = ventaRepository;
        this.detalleVentaRepository = detalleVentaRepository;
        this.productoRepository = productoRepository;
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    @Transactional
    public Map<String, Object> crearPreferencia(Venta venta) {
        if (mpAccessToken == null || mpAccessToken.isBlank()) {
            throw new RuntimeException("Token de Mercado Pago no configurado");
        }

        try {
            log.info("Creando preferencia MP para venta {}", venta.getIdVenta());

            String backSuccess = baseUrl + "/api/pagos/retorno?status=success&id_venta=" + venta.getIdVenta();
            String backPending = baseUrl + "/api/pagos/retorno?status=pending&id_venta=" + venta.getIdVenta();
            String backFailure = baseUrl + "/api/pagos/retorno?status=failure&id_venta=" + venta.getIdVenta();

            Map<String, Object> body = new HashMap<>();
            Map<String, Object> item = new HashMap<>();
            item.put("id", "venta-" + venta.getIdVenta());
            item.put("title", "Compra #" + venta.getIdVenta());
            item.put("quantity", 1);
            item.put("unit_price", venta.getTotal().doubleValue());
            body.put("items", List.of(item));
            body.put("external_reference", String.valueOf(venta.getIdVenta()));

            Map<String, String> backUrls = new HashMap<>();
            backUrls.put("success", backSuccess);
            backUrls.put("pending", backPending);
            backUrls.put("failure", backFailure);
            body.put("back_urls", backUrls);
            body.put("auto_return", "approved");
            body.put("notification_url", baseUrl + "/api/pagos/webhook/mercadopago");

            log.info("Enviando body a MP: back_urls={}", body.get("back_urls"));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(mpAccessToken);

            String jsonBody = objectMapper.writeValueAsString(body);
            log.info("JSON enviado: {}", jsonBody);

            HttpEntity<String> request = new HttpEntity<>(jsonBody, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    MP_API_URL + "/checkout/preferences",
                    HttpMethod.POST,
                    request,
                    String.class
            );

            Map<String, Object> responseMap = objectMapper.readValue(response.getBody(), Map.class);
            if (responseMap == null || !responseMap.containsKey("init_point")) {
                throw new RuntimeException("Respuesta invalida de Mercado Pago");
            }

            String paymentUrl = (String) responseMap.get("init_point");
            String preferenceId = (String) responseMap.get("id");
            log.info("Preferencia creada: id={}, initPoint={}", preferenceId, paymentUrl);

            Pago pago = new Pago();
            pago.setVenta(venta);
            pago.setProveedor("MERCADO_PAGO");
            pago.setExternalId(String.valueOf(venta.getIdVenta()));
            pago.setPreferenceId(preferenceId);
            pago.setEstado("CREADO");
            pago.setMonto(venta.getTotal());
            pagoRepository.save(pago);

            Map<String, Object> result = new HashMap<>();
            result.put("idVenta", venta.getIdVenta());
            result.put("paymentUrl", paymentUrl);
            result.put("status", "success");
            result.put("estado", "PENDIENTE_PAGO");
            return result;

        } catch (Exception e) {
            log.error("Error creando preferencia MP: {}", e.getMessage(), e);
            throw new RuntimeException("Error al crear preferencia: " + e.getMessage());
        }
    }

    @Transactional
    public void procesarWebhook(Map<String, Object> body) {
        try {
            String type = (String) body.get("type");
            if (!"payment".equals(type)) {
                return;
            }

            Map<String, Object> data = (Map<String, Object>) body.get("data");
            if (data == null || !data.containsKey("id")) {
                return;
            }

            Long paymentId = Long.parseLong(data.get("id").toString());
            log.info("Webhook payment_id={}", paymentId);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(mpAccessToken);

            ResponseEntity<Map> response = restTemplate.exchange(
                    MP_API_URL + "/v1/payments/" + paymentId,
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    Map.class
            );

            Map<String, Object> payment = response.getBody();
            if (payment == null) return;

            String externalRef = (String) payment.get("external_reference");
            if (externalRef == null) return;

            Integer idVenta = Integer.parseInt(externalRef);
            String mpStatus = (String) payment.get("status");
            aplicarEstadoPago(idVenta, mpStatus, paymentId);

        } catch (Exception e) {
            log.error("Error procesando webhook: {}", e.getMessage(), e);
        }
    }

    @Transactional
    public void verificarPagoMp(Integer idVenta, Long paymentId) {
        try {
            Pago pago = obtenerPagoPorVenta(idVenta);
            if (pago == null || "APROBADO".equals(pago.getEstado())) {
                return;
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(mpAccessToken);

            ResponseEntity<Map> response = restTemplate.exchange(
                    MP_API_URL + "/v1/payments/" + paymentId,
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    Map.class
            );

            Map<String, Object> payment = response.getBody();
            if (payment != null) {
                String mpStatus = (String) payment.get("status");
                aplicarEstadoPago(idVenta, mpStatus, paymentId);
            }

        } catch (Exception e) {
            log.error("Error verificando pago {} para venta {}: {}", paymentId, idVenta, e.getMessage());
        }
    }

    @Transactional
    public void verificarYPagarSiAprobado(Integer idVenta) {
        try {
            Pago pago = obtenerPagoPorVenta(idVenta);
            if (pago == null || "APROBADO".equals(pago.getEstado())) {
                return;
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(mpAccessToken);

            String url = MP_API_URL + "/v1/payments/search?external_reference=" + idVenta;
            ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(headers), Map.class
            );

            Map<String, Object> responseBody = response.getBody();
            if (responseBody != null && responseBody.containsKey("results")) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> results = (List<Map<String, Object>>) responseBody.get("results");
                if (!results.isEmpty()) {
                    Map<String, Object> payment = results.get(0);
                    String mpStatus = (String) payment.get("status");
                    Long mpPaymentId = payment.get("id") != null ? Long.parseLong(payment.get("id").toString()) : null;
                    aplicarEstadoPago(idVenta, mpStatus, mpPaymentId);
                }
            }
        } catch (Exception e) {
            log.error("Error verificando pago para venta {}: {}", idVenta, e.getMessage());
        }
    }

    private void aplicarEstadoPago(Integer idVenta, String mpStatus, Long mpPaymentId) {
        try {
            Pago pago = obtenerPagoPorVenta(idVenta);
            Venta venta = ventaRepository.findById(idVenta)
                    .orElseThrow(() -> new RuntimeException("Venta no encontrada: " + idVenta));

            log.info("Estado MP para venta {}: {}", idVenta, mpStatus);

            if (pago.getPaymentIdMp() == null && mpPaymentId != null) {
                pago.setPaymentIdMp(String.valueOf(mpPaymentId));
            }

            if ("approved".equals(mpStatus) && !"APROBADO".equals(pago.getEstado())) {
                pago.setEstado("APROBADO");
                pago.setFechaConfirmacion(LocalDateTime.now());
                venta.setEstado("PAGADA");
                descontarStock(venta);
                log.info("Venta {} marcada como PAGADA", idVenta);
            } else if ("pending".equals(mpStatus) || "in_process".equals(mpStatus)) {
                pago.setEstado("PENDIENTE");
            } else if ("rejected".equals(mpStatus)) {
                pago.setEstado("RECHAZADO");
                venta.setEstado("RECHAZADA");
            } else if ("cancelled".equals(mpStatus) || "refunded".equals(mpStatus)) {
                pago.setEstado("CANCELADO");
                venta.setEstado("CANCELADA");
            }

            pagoRepository.save(pago);
            ventaRepository.save(venta);
        } catch (Exception e) {
            log.error("Error aplicando estado: {}", e.getMessage(), e);
        }
    }

    private void descontarStock(Venta venta) {
        List<DetalleVenta> detalles = detalleVentaRepository.findByVenta_IdVenta(venta.getIdVenta());
        for (DetalleVenta detalle : detalles) {
            Producto producto = detalle.getProducto();
            if (producto.getStock() != null && producto.getStock() >= detalle.getCantidad()) {
                producto.setStock(producto.getStock() - detalle.getCantidad());
                productoRepository.save(producto);
            }
        }
    }

    public Pago obtenerPagoPorVenta(Integer idVenta) {
        return pagoRepository.findByVenta_IdVenta(idVenta).stream()
                .filter(p -> "MERCADO_PAGO".equals(p.getProveedor()))
                .findFirst()
                .orElse(null);
    }
}
