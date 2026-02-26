package com.example.rag.config;

import com.example.rag.domain.UserInfo;
import com.example.rag.enums.Roles;
import com.example.rag.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class AfterBootstrapJob {

    private final UserService userService;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    @Value("${app.bootstrap-admin.username}")
    private String username;

    public AfterBootstrapJob(UserService userService, BCryptPasswordEncoder bCryptPasswordEncoder) {
        this.userService = userService;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onReady(ApplicationReadyEvent event) {
        Optional<UserInfo> userInfo = userService.loadUserByUsername(username);
        if (userInfo.isEmpty()) {
            UserInfo user = new UserInfo();
            user.setUsername(username);
            user.setPassword(bCryptPasswordEncoder.encode(username));
            user.setEnabled(Boolean.TRUE);
            user.setRoles(List.of(Roles.ADMIN, Roles.USER, Roles.BOT));
            userService.save(user);
        }
    }
}