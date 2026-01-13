package com.commerceteam.dto;

import lombok.Getter;

@Getter
public class AdminUpdateRequest {
    private String name;
    private String email;
    private String password;
}
