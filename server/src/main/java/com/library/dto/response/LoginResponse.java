package com.library.dto.response;

import lombok.Data;

import java.util.Map;

@Data
public class LoginResponse {
    private String token;
    private Map<String, Object> userInfo;
}
