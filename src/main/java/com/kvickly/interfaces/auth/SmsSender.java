package com.kvickly.interfaces.auth;

public interface SmsSender {
    void sendSms(String phone, String message);
}
