package com.spikeanalyzer.controller;

import com.spikeanalyzer.dto.UserRegisterRequest;
import com.spikeanalyzer.dto.UserRegisterResponse;
import com.spikeanalyzer.service.ApiUserService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private ApiUserService apiUserService;

    @Operation(summary = "Register a new user", description = "Creates a new user account with a BCrypt-hashed password and default USER role. Returns the created user details, or 400 if the username is already taken or invalid.")
    @PostMapping("/register")
    public ResponseEntity<UserRegisterResponse> registerUser(@RequestBody UserRegisterRequest request) {
        UserRegisterResponse created = apiUserService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
