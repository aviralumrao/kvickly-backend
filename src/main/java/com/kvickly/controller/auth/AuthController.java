package com.kvickly.controller.auth;

import com.kvickly.config.AppConfigProperties;
import com.kvickly.dto.auth.AuthResponseDto;
import com.kvickly.dto.auth.OtpRequestDto;
import com.kvickly.dto.auth.VerifyRequestDto;
import com.kvickly.interfaces.auth.AuthServiceIntf;
import com.kvickly.interfaces.auth.OtpServiceIntf;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final OtpServiceIntf otpService;
    private final AuthServiceIntf authService;
    private final AppConfigProperties props;

    @PostMapping("/otp/request")
    public ResponseEntity<Void> requestOtp(@Valid @RequestBody OtpRequestDto request) {
        otpService.send(request.phone());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/otp/verify")
    public ResponseEntity<AuthResponseDto> verifyOtp(@Valid @RequestBody VerifyRequestDto request) {
        AuthResponseDto response = authService.verifyAndLogin(
                request.phone(),
                request.code(),
                request.deviceId(),
                request.role()
        );

        ResponseCookie cookie = ResponseCookie.from("refreshToken", response.refreshToken())
                .httpOnly(true)
                .secure(props.cookie().refreshSecure())
                .path("/auth/refresh")
                .maxAge(Duration.between(response.serverTime(), response.refreshExpiresAt()).getSeconds())
                .sameSite("Strict")
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(response);
    }
}
