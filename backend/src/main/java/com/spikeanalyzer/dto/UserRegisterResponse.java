package com.spikeanalyzer.dto;

import com.spikeanalyzer.entity.User;
import lombok.Getter;

@Getter
public class UserRegisterResponse {

    private final Long id;
    private final String username;
    private final String role;

    public UserRegisterResponse(Long id, String username, String role) {
        this.id = id;
        this.username = username;
        this.role = role;
    }

    public static UserRegisterResponse fromEntity(User user) {
        return new UserRegisterResponse(user.getId(), user.getUsername(), user.getRole());
    }
}
