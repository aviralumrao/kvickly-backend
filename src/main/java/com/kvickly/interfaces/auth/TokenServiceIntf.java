package com.kvickly.interfaces.auth;

import com.kvickly.entity.user.User;

public interface TokenServiceIntf {
    String generateAccessToken(User user);
    String generateRefreshToken();
    void purgeExpiredTokens();
}
