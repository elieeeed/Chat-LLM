package com.example.rag.service;

import com.example.rag.domain.UserInfo;
import com.example.rag.dto.AssignRoleDTO;
import com.example.rag.enums.Roles;
import com.example.rag.repository.UserInfoRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserInfoRepository userInfoRepository;
    private final PermissionService permissionService;

    public UserServiceImpl(UserInfoRepository userInfoRepository, PermissionService permissionService) {
        this.userInfoRepository = userInfoRepository;
        this.permissionService = permissionService;
    }

    @Override
    public Optional<UserInfo> loadUserByUsername(String username) {
        Optional<UserInfo> userInfo = userInfoRepository.findByUsername(username);
        return userInfo;
    }

    @Override
    public UserInfo save(UserInfo userInfo) {
        return userInfoRepository.save(userInfo);
    }

    @Override
    @PreAuthorize("@permissionService.isAdmin(authentication)")
    public Mono<Void> assignRoleToUserByAdmin(AssignRoleDTO assignRoleDTO) {
        return Mono.fromCallable(() -> {
                    UserInfo userInfo = userInfoRepository.findByUsername(assignRoleDTO.getUsername())
                            .orElseThrow(() -> new RuntimeException("User not found: " + assignRoleDTO.getUsername()));

                    List<Roles> rolesList = new ArrayList<>(userInfo.getRoles());

                    for (String role : assignRoleDTO.getRoles()) {
                        rolesList.add(Roles.valueOf(role));
                    }

                    userInfo.setRoles(new LinkedHashSet<>(rolesList).stream().toList());
                    userInfoRepository.save(userInfo);
                    return (Void) null;
                })
                .subscribeOn(Schedulers.boundedElastic())
                .then();
    }
}
