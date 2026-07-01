package com.sfj.digitalportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto {

    private Long id;
    private String name;
    private String username;
    private String role;
    private String status;
    private String email;
    private String phone;
    private String department;
    private String profileImage;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastLogin;
    private Integer failedLoginAttempts;
    private Boolean accountLocked;
    private Boolean enabled;
    private Boolean deleted;
    private Boolean passwordChanged;
}
