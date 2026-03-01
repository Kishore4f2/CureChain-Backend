package com.curechain.service;

import com.curechain.dto.AuthResponse;
import com.curechain.dto.LoginRequestDTO;
import com.curechain.dto.RegisterRequestDTO;

public interface AuthService {
    AuthResponse register(RegisterRequestDTO request);

    AuthResponse login(LoginRequestDTO request);
}
