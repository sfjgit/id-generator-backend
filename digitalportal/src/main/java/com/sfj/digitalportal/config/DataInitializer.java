package com.sfj.digitalportal.config;

import com.sfj.digitalportal.dto.UserDto;
import com.sfj.digitalportal.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;

    @Override
    public void run(String... args) {
        initializeDefaultHRUser();
    }

    private void initializeDefaultHRUser() {
        if (userService.findByUsername("hradmin").isEmpty()) {
            UserDto hrUser = new UserDto();
            hrUser.setName("HR Administrator");
            hrUser.setUsername("hradmin");
            hrUser.setRole("HR");
            hrUser.setEmail("hradmin@sfj.com");

            try {
                UserDto createdUser = userService.createUser(hrUser);
                log.info("Default HR user created successfully: {}", createdUser.getUsername());
                log.info("Default password: hradmin@SFJ2024");
                log.info("Please change this password after first login.");
            } catch (Exception e) {
                log.error("Failed to create default HR user: {}", e.getMessage());
            }
        } else {
            log.info("Default HR user already exists.");
        }
    }
}
