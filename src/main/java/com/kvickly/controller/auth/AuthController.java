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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final String REFRESH_COOKIE = "refreshToken";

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
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie(response).toString())
                .body(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDto> refresh(
            @CookieValue(value = REFRESH_COOKIE, required = false) String refreshToken) {
        AuthResponseDto response = authService.refresh(refreshToken);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie(response).toString())
                .body(response);
    }

    @PostMapping("/logout-all")
    public ResponseEntity<Void> logoutAll(@AuthenticationPrincipal Jwt jwt) {
        if (jwt != null) {
            authService.logoutAll(UUID.fromString(jwt.getSubject()));
        }
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE, "")
                .httpOnly(true)
                .secure(props.cookie().refreshSecure())
                .path("/auth/refresh")
                .maxAge(Duration.ZERO)
                .sameSite("Strict")
                .build();
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .build();
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(value = REFRESH_COOKIE, required = false) String refreshToken) {
        authService.logout(refreshToken);
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE, "")
                .httpOnly(true)
                .secure(props.cookie().refreshSecure())
                .path("/auth/refresh")
                .maxAge(Duration.ZERO)
                .sameSite("Strict")
                .build();
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .build();
    }

    private ResponseCookie refreshCookie(AuthResponseDto response) {
        return ResponseCookie.from(REFRESH_COOKIE, response.refreshToken())
                .httpOnly(true)
                .secure(props.cookie().refreshSecure())
                .path("/auth/refresh")
                .maxAge(Duration.between(response.serverTime(), response.refreshExpiresAt()).getSeconds())
                .sameSite("Strict")
                .build();
    }
}
