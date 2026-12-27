package com.spikeanalyzer.service;

import com.spikeanalyzer.entity.User;
import com.spikeanalyzer.repository.ApiUserRepository;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class ApiUserDetailsService implements UserDetailsService {

    @Autowired
    private ApiUserRepository repository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        Optional<User> savedUser = repository.findByUsername(username);
        if (savedUser.isEmpty()) {
            throw new UsernameNotFoundException("User not found: " + username);
        }
        User user = savedUser.get();
        return org.springframework.security.core.userdetails.User.withUsername(user.getUsername())
                .password(user.getPasswordHash())
                .roles(user.getRole())
                .build();
    }
}
