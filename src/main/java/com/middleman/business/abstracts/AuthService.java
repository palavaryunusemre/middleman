package com.middleman.business.abstracts;

import com.middleman.dto.AuthDto.*;

public interface AuthService {

    UserResponse register(RegisterRequest request);

    TokenResponse login(LoginRequest request);

    /** Rotates the refresh token: the presented one is revoked and a new pair is issued. */
    TokenResponse refresh(RefreshTokenRequest request);

    void logout(RefreshTokenRequest request);

    UserResponse me(Long userId);
}
