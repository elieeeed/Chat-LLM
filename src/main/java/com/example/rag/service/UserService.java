package com.example.rag.service;

import com.example.rag.domain.UserInfo;
import com.example.rag.dto.AssignRoleDTO;
import reactor.core.publisher.Mono;

import java.util.Optional;

public interface UserService {
    Optional<UserInfo> loadUserByUsername(String username);

    UserInfo save(UserInfo userInfo);

    Mono<Void> assignRoleToUserByAdmin(AssignRoleDTO assignRoleDTO);
}
