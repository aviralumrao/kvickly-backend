package com.kvickly.service.auth;

import com.kvickly.interfaces.auth.SmsSender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@ConditionalOnProperty(name = "app.sms.provider", havingValue = "log", matchIfMissing = true)
public class LogSmsSender implements SmsSender {

    @Override
    public void sendSms(String phone, String message) {
        log.info("SMS to [MASKED]: {}", message);
    }
}
