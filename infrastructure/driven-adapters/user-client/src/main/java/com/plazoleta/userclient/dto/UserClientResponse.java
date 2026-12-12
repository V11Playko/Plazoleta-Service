package com.plazoleta.userclient.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserClientResponse {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private RoleClientResponse role;
}
