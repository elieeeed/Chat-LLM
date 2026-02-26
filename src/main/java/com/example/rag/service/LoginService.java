package com.example.rag.service;

import com.example.rag.dto.LoginRequest;
import com.example.rag.dto.LoginResponse;
import com.example.rag.dto.SignInRequest;

public interface LoginService {

    LoginResponse login(LoginRequest loginRequest);

    LoginResponse signIn(SignInRequest signInRequest);
}
