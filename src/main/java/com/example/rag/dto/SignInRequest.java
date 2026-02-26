package com.example.rag.dto;

import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SignInRequest implements Serializable {
    private String email;
    private String password;
    private String username;
}
