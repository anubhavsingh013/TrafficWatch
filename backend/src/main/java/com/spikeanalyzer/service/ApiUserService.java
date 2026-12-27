package com.spikeanalyzer.service;

import com.spikeanalyzer.constants.AppConstants;
import com.spikeanalyzer.dto.UserRegisterRequest;
import com.spikeanalyzer.dto.UserRegisterResponse;
import com.spikeanalyzer.entity.User;
import com.spikeanalyzer.exception.BadRequestException;
import com.spikeanalyzer.repository.ApiUserRepository;
import com.spikeanalyzer.validator.ApiUserValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class ApiUserService {

    private static final Logger log = LoggerFactory.getLogger(ApiUserService.class);

    @Autowired
    private ApiUserRepository repository;

    @Autowired
    private ApiUserValidator validator;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserRegisterResponse registerUser(UserRegisterRequest request) {
        if (request == null) {
            throw new BadRequestException("Registration request body must not be null.");
        }
        validator.validateCreateRequest(request.getUsername(), request.getPassword());
        String username = request.getUsername().trim();
        if (repository.existsByUsername(username)) {
            throw new BadRequestException("Username '" + username + "' is already taken.");
        }
        String passwordHash = passwordEncoder.encode(request.getPassword());
        User saved = repository.save(new User(username, passwordHash, AppConstants.DEFAULT_ROLE));
        log.info("Registered new user username='{}' with role='{}'", username, AppConstants.DEFAULT_ROLE);
        return UserRegisterResponse.fromEntity(saved);
    }

    public void createUserIfAbsent(String username, String rawPassword) {
        validator.validateCreateRequest(username, rawPassword);
        if (repository.existsByUsername(username)) {
            return;
        }
        String passwordHash = passwordEncoder.encode(rawPassword);
        repository.save(new User(username, passwordHash, AppConstants.DEFAULT_ROLE));
    }
}
