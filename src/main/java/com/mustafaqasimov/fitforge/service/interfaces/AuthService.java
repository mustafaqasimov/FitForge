package com.mustafaqasimov.fitforge.service.interfaces;

import com.mustafaqasimov.fitforge.dto.request.LoginRequest;
import com.mustafaqasimov.fitforge.dto.request.RegisterRequest;
import com.mustafaqasimov.fitforge.dto.response.AuthResult;

public interface AuthService {
    AuthResult register(RegisterRequest request);

    AuthResult login(LoginRequest request);

    AuthResult refresh(String rawRefreshToken);

    void logout(String rawRefreshToken, String bearerToken, Long userId);

    void logoutAll(Long userId);
}
