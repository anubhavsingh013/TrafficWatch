package com.spikeanalyzer.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRegisterRequest {

    private String username;
    private String password;

    public UserRegisterRequest() {
    }

    public UserRegisterRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }
}
