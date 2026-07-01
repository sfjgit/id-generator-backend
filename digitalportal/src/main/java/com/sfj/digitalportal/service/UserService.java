package com.sfj.digitalportal.service;

import com.sfj.digitalportal.dto.UserDto;
import com.sfj.digitalportal.entity.User;
import com.sfj.digitalportal.exception.ResourceNotFoundException;
import com.sfj.digitalportal.repository.UserRepository;
import com.sfj.digitalportal.util.ValidationUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserDto createUser(UserDto userDto) {
        if (!ValidationUtil.isValidUsername(userDto.getUsername())) {
            throw new IllegalArgumentException("Invalid username format");
        }

        if (userDto.getEmail() != null && !ValidationUtil.isValidEmail(userDto.getEmail())) {
            throw new IllegalArgumentException("Invalid email format");
        }

        if (!ValidationUtil.isValidRole(userDto.getRole())) {
            throw new IllegalArgumentException("Invalid role format");
        }

        if (userRepository.existsByUsername(userDto.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        if (userDto.getEmail() != null && userRepository.existsByEmail(userDto.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = User.builder()
                .name(ValidationUtil.sanitizeInput(userDto.getName()))
                .username(userDto.getUsername())
                .password(passwordEncoder.encode(userDto.getUsername() + "@SFJ2024"))
                .role(userDto.getRole())
                .status("ACTIVE")
                .email(userDto.getEmail())
                .build();

        User savedUser = userRepository.save(user);
        return mapToDto(savedUser);
    }

    public Optional<UserDto> findByUsername(String username) {
        if (!ValidationUtil.isValidUsername(username)) {
            return Optional.empty();
        }
        return userRepository.findByUsername(username)
                .map(this::mapToDto);
    }

    public Optional<UserDto> findByUsernameAndStatus(String username, String status) {
        if (!ValidationUtil.isValidUsername(username) || !ValidationUtil.isValidStatus(status)) {
            return Optional.empty();
        }
        return userRepository.findByUsernameAndStatus(username, status)
                .map(this::mapToDto);
    }

    public UserDto updateLastLogin(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        user.setLastLogin(LocalDateTime.now());
        user.setFailedLoginAttempts(0);
        User savedUser = userRepository.save(user);
        return mapToDto(savedUser);
    }

    public void incrementFailedLoginAttempts(String username) {
        if (!ValidationUtil.isValidUsername(username)) {
            return;
        }
        
        User user = userRepository.findByUsername(username)
                .orElse(null);
        
        if (user == null) {
            return;
        }
        
        user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
        
        if (user.getFailedLoginAttempts() >= 5) {
            user.setAccountLocked(true);
        }
        
        userRepository.save(user);
    }

    public void resetFailedLoginAttempts(String username) {
        if (!ValidationUtil.isValidUsername(username)) {
            return;
        }
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setFailedLoginAttempts(0);
        user.setAccountLocked(false);
        userRepository.save(user);
    }

    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public Optional<UserDto> getUserById(Long id) {
        return userRepository.findById(id)
                .map(this::mapToDto);
    }

    private UserDto mapToDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .name(user.getName())
                .username(user.getUsername())
                .role(user.getRole())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .lastLogin(user.getLastLogin())
                .email(user.getEmail())
                .build();
    }
}
