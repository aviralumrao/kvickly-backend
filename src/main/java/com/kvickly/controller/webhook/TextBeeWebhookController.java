package com.kvickly.controller.webhook;

import com.kvickly.config.AppConfigProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;

@Slf4j
@RestController
@RequestMapping("/api/v1/webhooks")
@RequiredArgsConstructor
public class TextBeeWebhookController {

    private final AppConfigProperties props;

    @PostMapping("/textbee")
    public ResponseEntity<Void> handleTextBeeWebhook(
            @RequestBody byte[] payload,
            @RequestHeader(value = "X-Textbee-Signature", required = false) String signature) {

        String secret = props.sms().webhookSecret();
        if (secret == null || secret.isBlank() || signature == null || !verifySignature(payload, signature, secret)) {
            log.warn("Invalid TextBee webhook signature received");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        log.info("Received valid TextBee webhook notification");
        return ResponseEntity.ok().build();
    }

    private boolean verifySignature(byte[] payload, String signatureHeader, String secret) {
        try {
            String timestamp = null;
            String signature = null;
            for (String part : signatureHeader.split(",")) {
                String[] pair = part.trim().split("=", 2);
                if (pair.length != 2) {
                    return false;
                }
                if (pair[0].equals("t")) {
                    timestamp = pair[1];
                } else if (pair[0].equals("v1")) {
                    signature = pair[1];
                }
            }
            if (timestamp == null || !timestamp.matches("[0-9]+")
                    || signature == null || !signature.matches("[0-9a-fA-F]{64}")) {
                return false;
            }
            long timestampSeconds = Long.parseLong(timestamp);
            long now = Instant.now().getEpochSecond();
            if (timestampSeconds < now - 300 || timestampSeconds > now + 300) {
                return false;
            }

            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            mac.update((timestamp + ".").getBytes(StandardCharsets.UTF_8));
            byte[] computed = mac.doFinal(payload);
            byte[] received = HexFormat.of().parseHex(signature);
            return MessageDigest.isEqual(computed, received);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            log.error("TextBee webhook signature verification is unavailable", e);
            return false;
        }
    }
}
