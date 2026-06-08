package com.example.razpay.Service;

import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.razpay.Exceptions.ResourceNotFoundException;
import com.example.razpay.Models.PaymentModel;
import com.example.razpay.Repository.PaymentRepo;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;

@Service
public class PaymentService {

    @Autowired
    private RazorpayClient rClient;

    @Autowired
    private PaymentRepo paymentRepo;

    @Value("${razorpay.api.key}")
    private String apiKey;

    @Value("${razorpay.api.secret}")
    private String keySecret;

    public Order createOrder(PaymentModel entity) throws RazorpayException {

        if (entity.getAppName() == null || entity.getAppName().trim().isEmpty()) {
            entity.setAppName("Quizify");
        }

        if (entity.getPurpose() == null || entity.getPurpose().trim().isEmpty()) {
            entity.setPurpose("Premium Subscription");
        }

        String currency = entity.getCurrency() != null && !entity.getCurrency().trim().isEmpty()
                ? entity.getCurrency()
                : "INR";
        entity.setCurrency(currency);

        String receipt = entity.getReceipt() != null && !entity.getReceipt().trim().isEmpty()
                ? entity.getReceipt()
                : "txn_" + System.currentTimeMillis();
        entity.setReceipt(receipt);

        JSONObject options = new JSONObject();
        options.put("amount", entity.getAmount());
        options.put("currency", currency);
        options.put("receipt", receipt);

        Order order = rClient.orders.create(options);

        entity.setStatus("Pending");
        entity.setPaymentId(null);
        entity.setOrderId(order.get("id"));

        paymentRepo.save(entity);

        return order;
    }

    public boolean verifySignature(Map<String, String> data) throws RazorpayException {
        String orderId = data.get("razorpay_order_id");
        String paymentId = data.get("razorpay_payment_id");
        String signature = data.get("razorpay_signature");

        JSONObject options = new JSONObject();
        options.put("razorpay_order_id", orderId);
        options.put("razorpay_payment_id", paymentId);
        options.put("razorpay_signature", signature);

        boolean isVerified = Utils.verifyPaymentSignature(options, keySecret);

        if (isVerified) {
            PaymentModel pModel = paymentRepo
                    .findByOrderId(orderId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Order not found : " + orderId));
            pModel.setStatus("Success");
            pModel.setPaymentId(paymentId);
            paymentRepo.save(pModel);
        }
        return isVerified;
    }

    public String verifyCheckoutPayment(String appId, Long transactionId, String razorpay_payment_id,
            String razorpay_order_id, String razorpay_signature) {
        try {
            JSONObject options = new JSONObject();
            options.put("razorpay_order_id", razorpay_order_id);
            options.put("razorpay_payment_id", razorpay_payment_id);
            options.put("razorpay_signature", razorpay_signature);

            boolean isVerified = Utils.verifyPaymentSignature(options, keySecret);

            if (isVerified) {
                PaymentModel pModel = paymentRepo
                        .findById(transactionId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Transaction not found: " + transactionId));

                if (pModel.getOrderId() != null && !pModel.getOrderId().equals(razorpay_order_id)) {
                    throw new IllegalArgumentException("Order ID mismatch.");
                }

                pModel.setStatus("Success");
                pModel.setPaymentId(razorpay_payment_id);
                paymentRepo.save(pModel);

                return "http://localhost:8080/?status=success&transactionId=" + transactionId;
            } else {
                throw new IllegalArgumentException("Signature verification failed.");
            }
        } catch (RazorpayException e) {
            throw new IllegalArgumentException("Razorpay signature verification failed: " + e.getMessage(), e);
        }
    }

}
