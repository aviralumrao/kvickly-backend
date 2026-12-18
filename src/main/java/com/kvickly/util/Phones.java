package com.kvickly.util;

import com.kvickly.exception.ApiException;
import org.springframework.http.HttpStatus;

public final class Phones {

    private Phones() {}

    public static String norm(String phone) {
        if (phone == null || !phone.matches("^[6-9]\\d{9}$")) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_PHONE_NUMBER",
                    "Phone number must be a 10-digit Indian mobile number"
            );
        }
        return "+91" + phone;
    }
}
