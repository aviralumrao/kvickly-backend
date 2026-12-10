package com.kvickly.interfaces.auth;

import com.kvickly.service.auth.AuthService;

public interface AuthServiceIntf {
    AuthService.AuthResult verifyAndLogin(String rawPhone, String code, String deviceId, String requestedRole);
}
