package com.kvickly.interfaces.auth;

public interface OtpServiceIntf {
    void send(String rawPhone);
    void verify(String rawPhone, String code);
}
