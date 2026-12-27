package com.spikeanalyzer.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.spikeanalyzer.entity.User;
import com.spikeanalyzer.repository.ApiUserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@ExtendWith(MockitoExtension.class)
class ApiUserDetailsServiceTest {

    @Mock
    private ApiUserRepository repository;

    @InjectMocks
    private ApiUserDetailsService service;

    @Test
    void loadUserByUsername_Test() {
        when(repository.findByUsername("admin"))
                .thenReturn(Optional.of(new User("admin", "hashed-value", "USER")));

        UserDetails details = service.loadUserByUsername("admin");
        assertEquals("admin", details.getUsername());
        assertEquals("hashed-value", details.getPassword());
        assertEquals("ROLE_USER", details.getAuthorities().iterator().next().getAuthority());

        when(repository.findByUsername("ghost")).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("ghost"));
    }
}
