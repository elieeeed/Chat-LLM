package com.example.rag.validator;

import com.example.rag.dto.LoginRequest;
import com.example.rag.dto.SignInRequest;

public class LoginValidator {
    public static void loginValidator(LoginRequest loginRequest) {
        if (loginRequest == null) {
            throw new RuntimeException("invalid login request");
        }
        if (loginRequest.getUsername() == null) {
            throw new RuntimeException("please, enter username");
        }
        if (loginRequest.getPassword() == null) {
            throw new RuntimeException("please, enter password");
        }
    }

    public static void signInValidator(SignInRequest signInRequest) {

    }
}
