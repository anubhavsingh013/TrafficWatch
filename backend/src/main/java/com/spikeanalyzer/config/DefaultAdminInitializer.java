package com.spikeanalyzer.config;

import com.spikeanalyzer.service.ApiUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DefaultAdminInitializer implements ApplicationRunner {

    @Autowired
    private ApiUserService apiUserService;

    @Value("${app.security.default-admin.username}")
    private String adminUsername;

    @Value("${app.security.default-admin.password}")
    private String adminPassword;

    @Override
    public void run(ApplicationArguments args) {
        apiUserService.createUserIfAbsent(adminUsername, adminPassword);
    }
}
