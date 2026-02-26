package com.example.rag.service;

import com.example.rag.enums.Roles;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("permissionService")
public class PermissionService {

    public Boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream().anyMatch(g -> g.getAuthority().equals(Roles.ADMIN.getCode()));
    }
}
