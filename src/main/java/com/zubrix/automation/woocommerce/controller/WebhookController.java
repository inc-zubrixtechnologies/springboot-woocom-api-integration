package com.zubrix.automation.woocommerce.controller;

import tools.jackson.databind.ObjectMapper;
import com.zubrix.automation.woocommerce.model.ProductPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.Map;

@RestController
@RequestMapping("/api/woocommerce/webhook")
public class WebhookController {

    private static final Logger log = LoggerFactory.getLogger(WebhookController.class);

    @Value("${app.woocommerce.secret}")
    private String webhookSecret;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostMapping("/product")
    public ResponseEntity<Map<String, String>> handleProductWebhook(
            @RequestHeader(value = "x-wc-webhook-topic", required = false) String topic,
            @RequestHeader(value = "x-wc-webhook-signature", required = false) String signature,
            @RequestBody String rawBody) {

        log.info("Received WooCommerce webhook - Topic: {}", topic);
        log.debug("Raw payload: {}", rawBody);

        // Validate signature
        if (!isValidSignature(rawBody, signature)) {
            log.warn("Invalid webhook signature received");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid signature"));
        }

        try {
            ProductPayload payload = objectMapper.readValue(rawBody, ProductPayload.class);

            switch (topic != null ? topic : "") {
                case "product.created" -> log.info("Product CREATED - ID: {}, Name: {}", payload.getId(), payload.getName());
                case "product.updated" -> log.info("Product UPDATED - ID: {}, Name: {}", payload.getId(), payload.getName());
                case "product.deleted" -> log.info("Product DELETED - ID: {}", payload.getId());
                default -> {
                    log.warn("Unknown topic: {}", topic);
                    return ResponseEntity.badRequest()
                            .body(Map.of("error", "Unknown topic: " + topic));
                }
            }
        } catch (Exception e) {
            log.error("Failed to parse payload: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid payload"));
        }

        return ResponseEntity.ok(Map.of("status", "received", "topic", topic));
    }

    private boolean isValidSignature(String payload, String signature) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(webhookSecret.getBytes(), "HmacSHA256");
            mac.init(secretKey);
            String computed = Base64.getEncoder().encodeToString(mac.doFinal(payload.getBytes()));
            return computed.equals(signature);
        } catch (Exception e) {
            log.error("Signature validation error: {}", e.getMessage());
            return false;
        }
    }
}