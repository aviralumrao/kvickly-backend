package com.kvickly.service.worker;

import com.kvickly.config.kyc.KycConfigProperties;
import com.kvickly.exception.ApiException;
import com.kvickly.interfaces.worker.DigiLockerClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
@ConditionalOnProperty(name = "app.kyc.provider", havingValue = "setu")
class SetuDigiLockerClient implements DigiLockerClient {

    private static final String PROVIDER = "SETU_DIGILOCKER";
    private static final long DEFAULT_TIMEOUT_SECONDS = 15;

    private final RestClient client;
    private final String redirectUrl;

    SetuDigiLockerClient(KycConfigProperties props) {
        KycConfigProperties.Setu setu = requireValidConfig(props.setu());
        this.redirectUrl = setu.redirectUrl();
        this.client = buildRestClient(setu);
    }

    @Override
    public String providerName() {
        return PROVIDER;
    }

    @Override
    public DigiLockerSession createRequest() {
        SetuCreateResponse response = client.post()
                .uri("/api/digilocker/")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("redirectUrl", redirectUrl))
                .retrieve()
                .body(SetuCreateResponse.class);

        if (response == null || response.id() == null || isBlank(response.url())) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "KYC_PROVIDER_ERROR", "Invalid DigiLocker response");
        }

        return new DigiLockerSession(
                response.id(),
                response.status(),
                response.url(),
                response.validUpto()
        );
    }

    @Override
    public DigiLockerStatus getStatus(UUID requestId) {
        SetuStatusResponse response = client.get()
                .uri("/api/digilocker/{id}/status", requestId)
                .retrieve()
                .body(SetuStatusResponse.class);

        if (response == null || response.id() == null) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "KYC_PROVIDER_ERROR", "Invalid DigiLocker status response");
        }

        return new DigiLockerStatus(response.id(), response.status(), response.validUpto());
    }

    @Override
    public DigiLockerAadhaarData fetchAadhaar(UUID requestId) {
        SetuAadhaarResponse response = client.get()
                .uri("/api/digilocker/{id}/aadhaar", requestId)
                .retrieve()
                .body(SetuAadhaarResponse.class);

        if (response == null || response.aadhaar() == null) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "KYC_PROVIDER_ERROR", "Invalid Aadhaar response");
        }

        SetuAadhaar aadhaar = response.aadhaar();
        boolean signatureVerified = aadhaar.verified() != null
                && Boolean.TRUE.equals(aadhaar.verified().signature());

        return new DigiLockerAadhaarData(
                aadhaar.name(),
                aadhaar.dateOfBirth(),
                aadhaar.gender(),
                aadhaar.maskedNumber(),
                signatureVerified
        );
    }

    @Override
    public void revoke(UUID requestId) {
        client.get()
                .uri("/api/digilocker/{id}/revoke", requestId)
                .retrieve()
                .toBodilessEntity();
    }

    private static KycConfigProperties.Setu requireValidConfig(KycConfigProperties.Setu setu) {
        if (setu == null
                || isBlank(setu.baseUrl())
                || isBlank(setu.clientId())
                || isBlank(setu.clientSecret())
                || isBlank(setu.productInstanceId())
                || isBlank(setu.redirectUrl())) {
            throw new IllegalStateException("Setu DigiLocker properties are required when KYC_PROVIDER=setu");
        }
        return setu;
    }

    private static RestClient buildRestClient(KycConfigProperties.Setu setu) {
        long timeoutSeconds = setu.timeoutSeconds() > 0 ? setu.timeoutSeconds() : DEFAULT_TIMEOUT_SECONDS;
        Duration timeout = Duration.ofSeconds(timeoutSeconds);

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(timeout)
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(timeout);

        return RestClient.builder()
                .baseUrl(setu.baseUrl())
                .requestFactory(requestFactory)
                .defaultHeader("x-client-id", setu.clientId())
                .defaultHeader("x-client-secret", setu.clientSecret())
                .defaultHeader("x-product-instance-id", setu.productInstanceId())
                .build();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private record SetuCreateResponse(UUID id, String status, String url, Instant validUpto) {}

    private record SetuStatusResponse(UUID id, String status, Instant validUpto) {}

    private record SetuAadhaarResponse(SetuAadhaar aadhaar, UUID id, String status) {}

    private record SetuAadhaar(
            String name,
            String dateOfBirth,
            String gender,
            String maskedNumber,
            SetuVerified verified
    ) {}

    private record SetuVerified(Boolean email, Boolean phone, Boolean signature) {}
}
