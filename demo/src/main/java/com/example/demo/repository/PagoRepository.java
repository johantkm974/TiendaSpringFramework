package com.example.demo.repository;

import com.example.demo.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Integer> {
    Optional<Pago> findByExternalId(String externalId);
    Optional<Pago> findByPreferenceId(String preferenceId);
    Optional<Pago> findByPaymentIdMp(String paymentIdMp);
    List<Pago> findByVenta_IdVenta(Integer idVenta);
    Optional<Pago> findByVenta_IdVentaAndEstado(Integer idVenta, String estado);
}
