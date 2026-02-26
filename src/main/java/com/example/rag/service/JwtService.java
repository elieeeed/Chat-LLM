package com.example.rag.service;

import java.util.List;
import java.util.Map;

public interface JwtService {
    String generateToken(String username, List<String> roles);

    Map<String, Object> validateAndGetUsername(String token);
}
