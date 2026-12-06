package com.mustafaqasimov.fitforge.service.interfaces;


import com.mustafaqasimov.fitforge.dto.request.LoginRequest;
import com.mustafaqasimov.fitforge.dto.request.RegisterRequest;
import com.mustafaqasimov.fitforge.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
