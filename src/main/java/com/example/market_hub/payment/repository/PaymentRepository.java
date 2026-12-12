package com.example.market_hub.payment.repository;

import com.example.market_hub.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findById(String paymentId);
    Optional<Payment> findByOrderId(Long orderId);
}
