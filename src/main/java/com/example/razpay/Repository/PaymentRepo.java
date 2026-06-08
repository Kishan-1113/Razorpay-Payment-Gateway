package com.example.razpay.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.razpay.Models.PaymentModel;

@Repository
public interface PaymentRepo extends JpaRepository<PaymentModel, Long> {

    Optional<PaymentModel> findByOrderId(String orderId);
}
