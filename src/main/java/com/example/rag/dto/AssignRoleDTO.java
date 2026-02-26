package com.example.rag.dto;

import lombok.*;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssignRoleDTO implements Serializable {
    private String username;
    private List<String> roles;
}
