package com.spikeanalyzer.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.spikeanalyzer.dto.UserRegisterRequest;
import com.spikeanalyzer.dto.UserRegisterResponse;
import com.spikeanalyzer.entity.User;
import com.spikeanalyzer.exception.BadRequestException;
import com.spikeanalyzer.repository.ApiUserRepository;
import com.spikeanalyzer.validator.ApiUserValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class ApiUserServiceTest {

    @Mock
    private ApiUserRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Spy
    private ApiUserValidator validator = new ApiUserValidator();

    @InjectMocks
    private ApiUserService service;

    @Test
    void registerUser_Test() {
        UserRegisterRequest request = new UserRegisterRequest("anubhav", "secret1234");
        when(repository.existsByUsername("anubhav")).thenReturn(false);
        when(passwordEncoder.encode("secret1234")).thenReturn("hashed-pw");
        when(repository.save(any(User.class))).thenReturn(new User("anubhav", "hashed-pw", "USER"));

        UserRegisterResponse response = service.registerUser(request);
        assertEquals("anubhav", response.getUsername());
        assertEquals("USER", response.getRole());

        when(repository.existsByUsername("anubhav")).thenReturn(true);
        assertThrows(BadRequestException.class, () -> service.registerUser(request));
        assertThrows(BadRequestException.class, () -> service.registerUser(null));
    }

    @Test
    void createUserIfAbsent_Test() {
        when(repository.existsByUsername("newuser")).thenReturn(false);
        when(passwordEncoder.encode("admin123")).thenReturn("hashed-value");

        service.createUserIfAbsent("newuser", "admin123");

        when(repository.existsByUsername("existinguser")).thenReturn(true);
        service.createUserIfAbsent("existinguser", "admin123");

        verify(repository, times(1)).save(any(User.class));
    }
}
