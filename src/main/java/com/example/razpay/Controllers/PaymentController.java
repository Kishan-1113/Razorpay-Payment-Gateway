package com.example.razpay.Controllers;

import org.springframework.web.bind.annotation.RestController;

import com.example.razpay.Models.PaymentModel;
import com.example.razpay.Service.PaymentService;
import com.razorpay.Order;
import com.razorpay.RazorpayException;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService pService;

    PaymentController(PaymentService pService) {
        this.pService = pService;
    }

    @Value("${razorpay.api.key}")
    private String apiKey;

    @PostMapping("/create-order")
    public ResponseEntity<?> createOrder(@RequestBody PaymentModel entity) throws RazorpayException {
        if (entity == null || entity.getAmount() <= 0) {
            return ResponseEntity.badRequest().body("Invalid amount !");
        }

        Order order = pService.createOrder(entity);

        Map<String, Object> response = new HashMap<>();
        response.put("order_id", order.get("id"));
        response.put("amount", order.get("amount"));
        response.put("currency", order.get("currency"));
        // response.put("key", apiKey);

        return ResponseEntity.ok(response);

    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyPayment(@RequestBody VerifyPaymentRequest request) throws RazorpayException {
        if (request == null || isBlank(request.razorpay_payment_id()) || isBlank(request.razorpay_order_id())
                || isBlank(request.razorpay_signature())) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "razorpay_payment_id, razorpay_order_id, and razorpay_signature are required."));
        }
        Map<String, String> data = new HashMap<>();
        data.put("razorpay_order_id", request.razorpay_order_id());
        data.put("razorpay_payment_id", request.razorpay_payment_id());
        data.put("razorpay_signature", request.razorpay_signature());

        boolean valid = pService.verifySignature(data);

        if (valid) {
            return ResponseEntity.ok(
                    Map.of(
                            "status", "success",
                            "message", "Payment signature verified."));
        }

        throw new IllegalArgumentException("Signature mismatch.");

    }

    @PostMapping("/microservice/verify")
    public ResponseEntity<?> verify(@RequestBody MicroserviceVerifyRequest request) {
        if (request == null || isBlank(request.appId()) || request.transactionId() == null
                || isBlank(request.razorpay_payment_id()) || isBlank(request.razorpay_order_id())
                || isBlank(request.razorpay_signature())) {
            return ResponseEntity.badRequest().body(
                    Map.of("error",
                            "appId, transactionId, razorpay_payment_id, razorpay_order_id, and razorpay_signature are required."));
        }
        String redirectCallbackUrl = pService.verifyCheckoutPayment(
                request.appId(),
                request.transactionId(),
                request.razorpay_payment_id(),
                request.razorpay_order_id(),
                request.razorpay_signature());
        return ResponseEntity.ok(Map.of(
                "status", "verified",
                "redirectUrl", redirectCallbackUrl));
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static record VerifyPaymentRequest(String razorpay_payment_id, String razorpay_order_id,
            String razorpay_signature) {
    }

    public static record MicroserviceVerifyRequest(
            String appId,
            Long transactionId,
            String razorpay_payment_id,
            String razorpay_order_id,
            String razorpay_signature) {
    }

}
