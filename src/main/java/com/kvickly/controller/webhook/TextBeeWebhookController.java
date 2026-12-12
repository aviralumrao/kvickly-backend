package com.kvickly.controller.webhook;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("api/v1/webhooks")
public class TextBeeWebhookController {

    @PostMapping("/textbee")
    public ResponseEntity<Void> handleTextBeeWebhook(
            @RequestBody String payload,
            @RequestHeader(value = "x-webhook-signature",required = false)
            String signature){
        log.info("Recieved TextBee webhook notification");
        return ResponseEntity.ok().build();
    }
}
