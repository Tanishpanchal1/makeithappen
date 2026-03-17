package com.hyperlocal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import com.hyperlocal.entity.Role;

@Getter
@Setter
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private Long id;
    private String email;
    private String name;
    private Role role;
}
