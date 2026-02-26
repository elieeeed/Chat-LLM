package com.example.rag.service;

import com.example.rag.domain.UserInfo;
import com.example.rag.dto.LoginRequest;
import com.example.rag.dto.LoginResponse;
import com.example.rag.dto.SignInRequest;
import com.example.rag.enums.Roles;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LoginServiceImpl implements LoginService {
    private final BCryptPasswordEncoder passwordEncoder;
    private final UserService userService;
    private final JwtService jwtService;

    public LoginServiceImpl(BCryptPasswordEncoder passwordEncoder,
                            UserService userService,
                            JwtService jwtService) {
        this.passwordEncoder = passwordEncoder;
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        Optional<UserInfo> userInfo = userService.loadUserByUsername(loginRequest.getUsername());
        if (userInfo.isEmpty()) {
            throw new UsernameNotFoundException(loginRequest.getUsername());
        }
        if (!passwordEncoder.matches(loginRequest.getPassword(), userInfo.get().getPassword())) {
            throw new BadCredentialsException(loginRequest.getUsername());
        }
        List<String> roles = userInfo.get().getRoles().stream().map(Roles::getCode).toList();
        String token = jwtService.generateToken(loginRequest.getUsername(), roles);
        return LoginResponse
                .builder()
                .token(token)
                .build();
    }

    @Override
    public LoginResponse signIn(SignInRequest signInRequest) {
        Optional<UserInfo> userInfo = userService.loadUserByUsername(signInRequest.getUsername());
        if (userInfo.isPresent()) {
            throw new RuntimeException("user already exists");
        }
        saveUserInfo(signInRequest);
        String token = jwtService.generateToken(signInRequest.getUsername(), null);
        return LoginResponse
                .builder()
                .token(token)
                .build();
    }

    private void saveUserInfo(SignInRequest signInRequest) {
        UserInfo userInfo = createUserInfo(signInRequest);
        userService.save(userInfo);
    }

    private UserInfo createUserInfo(SignInRequest signInRequest) {
        UserInfo userInfo = new UserInfo();
        userInfo.setUsername(signInRequest.getUsername());
        userInfo.setPassword(passwordEncoder.encode(signInRequest.getPassword()));
        userInfo.setEmail(signInRequest.getEmail());
        userInfo.setEnabled(Boolean.TRUE);
        return userInfo;
    }
}
