package com.example.ecommerce.webhook;

import com.example.ecommerce.dto.MessageResponse;
import com.example.ecommerce.dto.PaymentWebhookRequest;
import com.example.ecommerce.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks")
public class PaymentWebhookController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/payment")
    public ResponseEntity<MessageResponse> handlePaymentWebhook(@RequestBody PaymentWebhookRequest request) {
        System.out.println("Received webhook: " + request.getPaymentId() + " - " + request.getStatus());

        paymentService.handleWebhook(request);

        return ResponseEntity.ok(new MessageResponse("Webhook processed"));
    }
}
