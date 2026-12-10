package com.kvickly.service.auth;

import com.kvickly.config.AppConfigProperties;
import com.kvickly.exception.ApiException;
import com.kvickly.interfaces.auth.SmsSender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@ConditionalOnProperty(name = "app.sms.provider", havingValue = "textbee")
public class TextBeeSmsSender implements SmsSender {

    private final RestClient client;

    public TextBeeSmsSender(AppConfigProperties props) {
        var sms = props.sms();
        if (sms.apiKey() == null || sms.apiKey().isBlank()) {
            throw new IllegalStateException("SMS_API_KEY is required when SMS_PROVIDER=textbee");
        }
        var http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(sms.timeoutSeconds()))
                .build();
        var factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(sms.timeoutSeconds()));
        this.client = RestClient.builder()
                .baseUrl(sms.baseUrl())
                .requestFactory(factory)
                .defaultHeader("x-api-key", sms.apiKey())
                .build();
    }

    @Override
    public void sendSms(String phone, String message) {
        try {
            client.post()
                    .uri("/api/v1/gateway/send-sms")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("recipients", List.of(phone), "message", message))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException ex) {
            log.error("TextBee SMS failed with status {}", ex.getStatusCode());
            throw new ApiException(HttpStatus.BAD_GATEWAY, "SMS_SEND_FAILED", "Failed to send SMS");
        } catch (RuntimeException ex) {
            log.error("TextBee SMS failed", ex);
            throw new ApiException(HttpStatus.BAD_GATEWAY, "SMS_SEND_FAILED", "Failed to send SMS");
        }
    }
}
