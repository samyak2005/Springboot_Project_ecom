package com.example.ecommerce.service;

import com.example.ecommerce.dto.PaymentRequest;
import com.example.ecommerce.dto.PaymentResponse;
import com.example.ecommerce.dto.PaymentWebhookRequest;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.Payment;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderService orderService;

    public PaymentResponse createPayment(PaymentRequest request) {
        // first check if order exists
        Order order = orderRepository.findById(request.getOrderId()).orElse(null);

        if (order == null) {
            throw new RuntimeException("Order not found");
        }

        if (!order.getStatus().equals("CREATED")) {
            throw new RuntimeException("Order cannot be paid");
        }

        // check if payment already exists
        Payment existingPayment = paymentRepository.findByOrderId(request.getOrderId()).orElse(null);
        if (existingPayment != null && existingPayment.getStatus().equals("SUCCESS")) {
            throw new RuntimeException("Payment already done");
        }

        // create new payment record
        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());
        payment.setStatus("PENDING");
        payment.setPaymentId("pay_" + UUID.randomUUID().toString().substring(0, 8));
        payment.setPaymentMethod(request.getPaymentMethod() != null ? request.getPaymentMethod() : "MOCK");
        payment.setCreatedAt(Instant.now());

        Payment saved = paymentRepository.save(payment);
        System.out.println("Payment created: " + saved.getPaymentId());

        // build response
        PaymentResponse response = new PaymentResponse();
        response.setPaymentId(saved.getPaymentId());
        response.setOrderId(saved.getOrderId());
        response.setAmount(saved.getAmount());
        response.setStatus(saved.getStatus());

        return response;
    }

    // this method is called by webhook
    public void handleWebhook(PaymentWebhookRequest request) {
        System.out.println("Webhook received for payment: " + request.getPaymentId());

        Payment payment = paymentRepository.findByPaymentId(request.getPaymentId()).orElse(null);

        if (payment == null) {
            payment = paymentRepository.findByOrderId(request.getOrderId()).orElse(null);
        }

        if (payment == null) {
            throw new RuntimeException("Payment not found");
        }

        // update payment status
        payment.setStatus(request.getStatus());
        paymentRepository.save(payment);

        // update order status based on payment result
        String orderStatus = request.getStatus().equals("SUCCESS") ? "PAID" : "FAILED";
        orderService.updateOrderStatus(payment.getOrderId(), orderStatus);
    }

    public Payment getPaymentByOrderId(String orderId) {
        return paymentRepository.findByOrderId(orderId).orElse(null);
    }
}
