package com.example.razpay.Models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Table(name = "rzpay_payments")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String source;

    @Column(nullable = false)
    private int amount;

    private String purpose;

    @Column(nullable = false)
    private String currency; // By default "INR"

    @Column(unique = true)
    private String orderId;

    private String paymentId;

    private String receipt;
    private String status; // Initially payment pending

    private String date_Time;

}
