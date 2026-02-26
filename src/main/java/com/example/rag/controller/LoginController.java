package com.example.rag.controller;

import com.example.rag.dto.AssignRoleDTO;
import com.example.rag.dto.LoginRequest;
import com.example.rag.dto.LoginResponse;
import com.example.rag.dto.SignInRequest;
import com.example.rag.service.LoginService;
import com.example.rag.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(value = "/api/v1")
public class LoginController {

    private final LoginService loginService;
    private final UserService userService;

    public LoginController(LoginService loginService, UserService userService) {
        this.loginService = loginService;
        this.userService = userService;
    }

    @PostMapping({"/login", "/login/"})
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        LoginResponse loginResponse = loginService.login(loginRequest);
        return ResponseEntity.ok(loginResponse);
    }

    @PostMapping({"/sign-in", "/sign-in/"})
    public ResponseEntity<LoginResponse> signIn(@RequestBody SignInRequest signInRequest) {
        LoginResponse loginResponse = loginService.signIn(signInRequest);
        return ResponseEntity.ok(loginResponse);
    }

    @PostMapping({"/assign-role-to-user", "/assign-role-to-user/"})
    public Mono<Void> assignRoleToUserByAdmin(@RequestBody AssignRoleDTO assignRoleDTO) {
        return userService.assignRoleToUserByAdmin(assignRoleDTO);
    }
}