package com.sfj.digitalportal.service;

import com.sfj.digitalportal.constants.UserRole;
import com.sfj.digitalportal.constants.UserStatus;
import com.sfj.digitalportal.dto.ChangePasswordDto;
import com.sfj.digitalportal.dto.CreateUserDto;
import com.sfj.digitalportal.dto.UpdateUserDto;
import com.sfj.digitalportal.dto.UserDto;
import com.sfj.digitalportal.dto.UserSearchCriteria;
import com.sfj.digitalportal.entity.AuditLog;
import com.sfj.digitalportal.entity.User;
import com.sfj.digitalportal.exception.ResourceNotFoundException;
import com.sfj.digitalportal.repository.UserRepository;
import com.sfj.digitalportal.repository.UserSpecification;
import com.sfj.digitalportal.util.ValidationUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UserManagementService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;

    public Page<UserDto> searchUsers(UserSearchCriteria criteria, int page, int size, String sortField, String sortDirection) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(sortDirection), sortField));
        return userRepository.findAll(UserSpecification.byCriteria(criteria), pageable)
                .map(this::mapToDto);
    }

    public UserDto createUser(CreateUserDto request, String performedBy) {
        log.info("Entering Service.createUser for username={}", request.getUsername());
        validateCreateUser(request);

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        var user = User.builder()
                .name(ValidationUtil.sanitizeInput(request.getName()))
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .phone(request.getPhone())
                .department(request.getDepartment())
                .role(request.getRole())
                .status(request.getStatus())
                .profileImage(request.getProfileImage())
                .createdBy(performedBy)
                .passwordChanged(false)
                .enabled(true)
                .deleted(false)
                .accountLocked(false)
                .failedLoginAttempts(0)
                .build();

        log.info("Saving user {} to repository", request.getUsername());
        var savedUser = userRepository.save(user);
        log.info("User saved successfully with id={}", savedUser.getId());
        auditLogService.recordAction(AuditLog.builder()
                .action("User Created")
                .username(savedUser.getUsername())
                .performedBy(performedBy)
                .ipAddress(null)
                .browser(null)
                .operatingSystem(null)
                .details("User created with role " + savedUser.getRole())
                .build());

        return mapToDto(savedUser);
    }

    public UserDto updateUser(Long id, UpdateUserDto request, String performedBy) {
        var user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));

        if (!user.getEmail().equals(request.getEmail()) && userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        user.setName(ValidationUtil.sanitizeInput(request.getName()));
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setDepartment(request.getDepartment());
        user.setRole(request.getRole());
        user.setStatus(request.getStatus());

        if (UserStatus.LOCKED.name().equals(request.getStatus())) {
            user.setAccountLocked(true);
        } else {
            user.setAccountLocked(false);
        }

        var updatedUser = userRepository.save(user);
        auditLogService.recordAction(AuditLog.builder()
                .action("User Updated")
                .username(updatedUser.getUsername())
                .performedBy(performedBy)
                .ipAddress(null)
                .browser(null)
                .operatingSystem(null)
                .details("User details updated")
                .build());

        return mapToDto(updatedUser);
    }

    public UserDto getUser(Long id) {
        return userRepository.findById(id)
                .map(this::mapToDto)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    public UserDto getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(this::mapToDto)
                .orElseThrow(() -> new ResourceNotFoundException("User", username));
    }

    public UserDto resetPassword(Long id, String performedBy) {
        var user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));

        String temporaryPassword = generateTemporaryPassword();
        user.setPassword(passwordEncoder.encode(temporaryPassword));
        user.setPasswordChanged(false);
        user.setAccountLocked(false);
        user.setFailedLoginAttempts(0);

        var updatedUser = userRepository.save(user);
        auditLogService.recordAction(AuditLog.builder()
                .action("Password Reset")
                .username(updatedUser.getUsername())
                .performedBy(performedBy)
                .ipAddress(null)
                .browser(null)
                .operatingSystem(null)
                .details("Temporary password generated")
                .build());

        return mapToDto(updatedUser);
    }

    public UserDto changePassword(String username, ChangePasswordDto request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("New password and confirm password must match");
        }

        var user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Old password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setPasswordChanged(true);
        var updatedUser = userRepository.save(user);
        auditLogService.recordAction(AuditLog.builder()
                .action("Password Changed")
                .username(updatedUser.getUsername())
                .performedBy(username)
                .ipAddress(null)
                .browser(null)
                .operatingSystem(null)
                .details("User changed own password")
                .build());

        return mapToDto(updatedUser);
    }

    public UserDto activateUser(Long id, String performedBy) {
        var user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        user.setStatus(UserStatus.ACTIVE.name());
        user.setEnabled(true);
        user.setDeleted(false);
        var updatedUser = userRepository.save(user);
        auditLogService.recordAction(AuditLog.builder()
                .action("User Activated")
                .username(updatedUser.getUsername())
                .performedBy(performedBy)
                .build());
        return mapToDto(updatedUser);
    }

    public UserDto deactivateUser(Long id, String performedBy) {
        var user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        user.setStatus(UserStatus.INACTIVE.name());
        user.setEnabled(false);
        var updatedUser = userRepository.save(user);
        auditLogService.recordAction(AuditLog.builder()
                .action("User Deactivated")
                .username(updatedUser.getUsername())
                .performedBy(performedBy)
                .build());
        return mapToDto(updatedUser);
    }

    public UserDto lockUser(Long id, String performedBy) {
        var user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        user.setStatus(UserStatus.LOCKED.name());
        user.setAccountLocked(true);
        var updatedUser = userRepository.save(user);
        auditLogService.recordAction(AuditLog.builder()
                .action("User Locked")
                .username(updatedUser.getUsername())
                .performedBy(performedBy)
                .build());
        return mapToDto(updatedUser);
    }

    public UserDto unlockUser(Long id, String performedBy) {
        var user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        user.setStatus(UserStatus.ACTIVE.name());
        user.setAccountLocked(false);
        user.setFailedLoginAttempts(0);
        var updatedUser = userRepository.save(user);
        auditLogService.recordAction(AuditLog.builder()
                .action("User Unlocked")
                .username(updatedUser.getUsername())
                .performedBy(performedBy)
                .build());
        return mapToDto(updatedUser);
    }

    public void deleteUser(Long id, String performedBy) {
        var user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        var username = user.getUsername();
        userRepository.delete(user);
        auditLogService.recordAction(AuditLog.builder()
                .action("User Deleted")
                .username(username)
                .performedBy(performedBy)
                .build());
    }

    private void validateCreateUser(CreateUserDto request) {
        if (!ValidationUtil.isValidUsername(request.getUsername())) {
            throw new IllegalArgumentException("Invalid username format");
        }
        if (!ValidationUtil.isValidEmail(request.getEmail())) {
            throw new IllegalArgumentException("Invalid email format");
        }
        if (!UserRole.isValid(request.getRole())) {
            throw new IllegalArgumentException("Invalid role");
        }
        if (!UserStatus.isValid(request.getStatus())) {
            throw new IllegalArgumentException("Invalid status");
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }
    }

    public UserDto mapToDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .name(user.getName())
                .username(user.getUsername())
                .role(user.getRole())
                .status(user.getStatus())
                .email(user.getEmail())
                .phone(user.getPhone())
                .department(user.getDepartment())
                .profileImage(user.getProfileImage())
                .createdBy(user.getCreatedBy())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .lastLogin(user.getLastLogin())
                .failedLoginAttempts(user.getFailedLoginAttempts())
                .accountLocked(user.getAccountLocked())
                .enabled(user.getEnabled())
                .deleted(user.getDeleted())
                .passwordChanged(user.getPasswordChanged())
                .build();
    }

    private String generateTemporaryPassword() {
        return "Temp#" + System.currentTimeMillis();
    }
}
