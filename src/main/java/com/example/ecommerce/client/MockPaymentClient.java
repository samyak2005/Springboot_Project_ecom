package com.example.ecommerce.client;

import com.example.ecommerce.dto.PaymentWebhookRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class MockPaymentClient {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${payment.mock.webhook-url}")
    private String webhookUrl;

    @Async
    public void processPayment(String paymentId, String orderId, Double amount) {
        try {
            Thread.sleep(3000);

            String status = Math.random() < 0.9 ? "SUCCESS" : "FAILED";

            PaymentWebhookRequest webhook = new PaymentWebhookRequest();
            webhook.setPaymentId(paymentId);
            webhook.setOrderId(orderId);
            webhook.setStatus(status);
            webhook.setAmount(amount);

            restTemplate.postForEntity(webhookUrl, webhook, String.class);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            System.out.println("Error calling webhook: " + e.getMessage());
        }
    }
}
