package com.kvickly.interfaces.auth;

import com.kvickly.dto.auth.AuthResponseDto;

public interface AuthServiceIntf {
    AuthResponseDto verifyAndLogin(String rawPhone, String code, String deviceId, String requestedRole);

    AuthResponseDto refresh(String rawRefreshToken);

    void logout(String rawRefreshToken);
}
