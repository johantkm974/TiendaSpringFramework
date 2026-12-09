package com.example.demo.controller;

import com.example.demo.model.Pago;
import com.example.demo.service.PagoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/pagos")
public class PagoController {

    private static final Logger log = LoggerFactory.getLogger(PagoController.class);
    private final PagoService pagoService;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public PagoController(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    @PostMapping("/webhook/mercadopago")
    public ResponseEntity<String> webhookMercadoPago(@RequestBody Map<String, Object> body) {
        try {
            pagoService.procesarWebhook(body);
            return ResponseEntity.ok("OK");
        } catch (Exception e) {
            return ResponseEntity.ok("OK");
        }
    }

    @GetMapping("/retorno")
    public ResponseEntity<String> retornoPago(
            @RequestParam(required = false) String status,
            @RequestParam(required = false, name = "id_venta") Integer idVenta,
            @RequestParam(required = false, name = "collection_id") Long collectionId,
            @RequestParam(required = false, name = "payment_id") Long paymentId,
            @RequestParam(required = false, name = "collection_status") String collectionStatus) {

        log.info("Retorno MP: status={}, idVenta={}, collectionStatus={}, paymentId={}", status, idVenta, collectionStatus, paymentId);

        String finalStatus = status;
        Integer finalIdVenta = idVenta;

        if (collectionStatus != null && finalStatus == null) {
            finalStatus = collectionStatus;
        }

        if (finalIdVenta != null) {
            if (paymentId != null) {
                pagoService.verificarPagoMp(finalIdVenta, paymentId);
            } else {
                pagoService.verificarYPagarSiAprobado(finalIdVenta);
            }
        }

        String paymentStatus;
        if ("approved".equals(finalStatus) || "success".equals(finalStatus)) {
            paymentStatus = "success";
        } else if ("pending".equals(finalStatus) || "in_process".equals(finalStatus)) {
            paymentStatus = "pending";
        } else if (finalIdVenta != null) {
            Pago pago = pagoService.obtenerPagoPorVenta(finalIdVenta);
            paymentStatus = (pago != null && "APROBADO".equals(pago.getEstado())) ? "success" : "failure";
        } else {
            paymentStatus = "failure";
        }

        String paymentParams = "payment=" + paymentStatus + (finalIdVenta != null ? "&id_venta=" + finalIdVenta : "");

        String html = "<!DOCTYPE html><html><head><meta http-equiv=\"refresh\" content=\"0;url=/tienda.html?" + paymentParams + "\"></head><body><script>window.location.href='/tienda.html?" + paymentParams + "'</script></body></html>";
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(html);
    }

    @GetMapping("/estado/{idVenta}")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public ResponseEntity<Map<String, Object>> estadoPago(@PathVariable Integer idVenta) {
        Pago pago = pagoService.obtenerPagoPorVenta(idVenta);
        if (pago == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of(
                "idPago", pago.getIdPago(),
                "estado", pago.getEstado(),
                "monto", pago.getMonto(),
                "proveedor", pago.getProveedor()
        ));
    }
}
