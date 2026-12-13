package com.kvickly.controller.user;

import com.kvickly.dto.user.MeResponseDto;
import com.kvickly.dto.user.UpdateNameRequestDto;
import com.kvickly.interfaces.user.UserServiceIntf;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
class UserController {

    private final UserServiceIntf userService;

    @GetMapping("/me")
    MeResponseDto me(@AuthenticationPrincipal Jwt jwt) {
        return userService.getMe(UUID.fromString(jwt.getSubject()));
    }

    @PostMapping("/me/name")
    MeResponseDto updateName(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody UpdateNameRequestDto request) {
        return userService.updateName(UUID.fromString(jwt.getSubject()), request.name());
    }
}
