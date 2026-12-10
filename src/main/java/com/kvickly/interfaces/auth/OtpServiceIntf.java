package com.kvickly.interfaces.auth;

import com.kvickly.dto.auth.OtpSendResult;

public interface OtpServiceIntf {
    void send(String rawPhone, String clientIp);
    boolean check(String rawPhone, String code);
}
