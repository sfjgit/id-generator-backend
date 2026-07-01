package com.sfj.digitalportal.controller;

import com.sfj.digitalportal.dto.ChangePasswordDto;
import com.sfj.digitalportal.dto.CreateUserDto;
import com.sfj.digitalportal.dto.UpdateUserDto;
import com.sfj.digitalportal.dto.UserDto;
import com.sfj.digitalportal.dto.UserSearchCriteria;
import com.sfj.digitalportal.service.UserManagementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserManagementController {

    private final UserManagementService userManagementService;

    @GetMapping
    public String listUsers(@RequestParam(value = "search", required = false) String search,
                            @RequestParam(value = "role", required = false) String role,
                            @RequestParam(value = "department", required = false) String department,
                            @RequestParam(value = "status", required = false) String status,
                            @RequestParam(value = "page", defaultValue = "0") int page,
                            @RequestParam(value = "size", defaultValue = "10") int size,
                            @RequestParam(value = "sort", defaultValue = "createdAt") String sort,
                            @RequestParam(value = "direction", defaultValue = "DESC") String direction,
                            Model model) {

        try {
            log.info("Loading users list - page: {}, size: {}, sort: {}, direction: {}", page, size, sort, direction);
            var criteria = UserSearchCriteria.builder()
                    .search(search)
                    .role(role)
                    .department(department)
                    .status(status)
                    .build();

            Page<UserDto> users = userManagementService.searchUsers(criteria, page, size, sort, direction);
            log.info("Found {} users", users.getTotalElements());

            model.addAttribute("users", users);
            model.addAttribute("search", search);
            model.addAttribute("role", role);
            model.addAttribute("department", department);
            model.addAttribute("status", status);
            model.addAttribute("currentPage", page);
            model.addAttribute("pageSize", size);
            model.addAttribute("sort", sort);
            model.addAttribute("direction", direction);
            model.addAttribute("pageNumbers", users.getTotalPages() > 0 ? java.util.stream.IntStream.range(0, users.getTotalPages()).toArray() : new int[0]);

            return "users";
        } catch (Exception e) {
            log.error("Error loading users list: {}", e.getMessage(), e);
            model.addAttribute("error", "Error loading users: " + e.getMessage());
            return "error";
        }
    }

    @GetMapping("/create")
    public String createUserForm(Model model) {
        model.addAttribute("createUserDto", new CreateUserDto());
        model.addAttribute("roles", List.of("SUPER_ADMIN", "ADMIN", "HR", "MANAGER", "EMPLOYEE"));
        model.addAttribute("statuses", List.of("ACTIVE", "INACTIVE", "LOCKED", "DISABLED"));
        return "user-create";
    }

    @PostMapping("/create")
    public String createUser(@Valid @ModelAttribute("createUserDto") CreateUserDto createUserDto,
                             BindingResult bindingResult,
                             Authentication authentication,
                             Model model) {
        log.info("Entering Controller.createUser for username={}", createUserDto.getUsername());
        if (bindingResult.hasErrors()) {
            log.warn("CreateUser validation failed for username={}", createUserDto.getUsername());
            model.addAttribute("roles", List.of("SUPER_ADMIN", "ADMIN", "HR", "MANAGER", "EMPLOYEE"));
            model.addAttribute("statuses", List.of("ACTIVE", "INACTIVE", "LOCKED", "DISABLED"));
            return "user-create";
        }

        try {
            log.info("Validation passed for createUserDto username={}", createUserDto.getUsername());
            userManagementService.createUser(createUserDto, authentication.getName());
            log.info("Redirecting to /users?success after creating username={}", createUserDto.getUsername());
            return "redirect:/users?success";
        } catch (IllegalArgumentException e) {
            log.error("CreateUser service validation failed for username={}: {}", createUserDto.getUsername(), e.getMessage());
            model.addAttribute("roles", List.of("SUPER_ADMIN", "ADMIN", "HR", "MANAGER", "EMPLOYEE"));
            model.addAttribute("statuses", List.of("ACTIVE", "INACTIVE", "LOCKED", "DISABLED"));
            model.addAttribute("error", e.getMessage());
            return "user-create";
        } catch (Exception e) {
            log.error("Unexpected error creating user for username={}: {}", createUserDto.getUsername(), e.getMessage(), e);
            model.addAttribute("roles", List.of("SUPER_ADMIN", "ADMIN", "HR", "MANAGER", "EMPLOYEE"));
            model.addAttribute("statuses", List.of("ACTIVE", "INACTIVE", "LOCKED", "DISABLED"));
            model.addAttribute("error", "An unexpected error occurred: " + e.getMessage());
            return "user-create";
        }
    }

    @GetMapping("/view/{id}")
    public String viewUser(@PathVariable Long id, Model model) {
        try {
            log.info("Fetching user with id={}", id);
            UserDto user = userManagementService.getUser(id);
            model.addAttribute("user", user);
            return "user-view";
        } catch (Exception e) {
            log.error("Error fetching user with id={}: {}", id, e.getMessage(), e);
            model.addAttribute("error", "Error loading user: " + e.getMessage());
            return "error";
        }
    }

    @GetMapping("/edit/{id}")
    public String editUser(@PathVariable Long id, Model model) {
        try {
            log.info("Loading edit form for user id={}", id);
            UserDto user = userManagementService.getUser(id);
            UpdateUserDto updateUserDto = UpdateUserDto.builder()
                    .id(user.getId())
                    .name(user.getName())
                    .email(user.getEmail())
                    .phone(user.getPhone())
                    .department(user.getDepartment())
                    .role(user.getRole())
                    .status(user.getStatus())
                    .profileImage(user.getProfileImage())
                    .build();

            model.addAttribute("updateUserDto", updateUserDto);
            model.addAttribute("roles", List.of("SUPER_ADMIN", "ADMIN", "HR", "MANAGER", "EMPLOYEE"));
            model.addAttribute("statuses", List.of("ACTIVE", "INACTIVE", "LOCKED", "DISABLED"));
            return "user-edit";
        } catch (Exception e) {
            log.error("Error loading edit form for user id={}: {}", id, e.getMessage(), e);
            model.addAttribute("error", "Error loading user: " + e.getMessage());
            return "error";
        }
    }

    @PostMapping("/edit/{id}")
    public String updateUser(@PathVariable Long id,
                             @Valid @ModelAttribute("updateUserDto") UpdateUserDto updateUserDto,
                             BindingResult bindingResult,
                             Authentication authentication,
                             Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", List.of("SUPER_ADMIN", "ADMIN", "HR", "MANAGER", "EMPLOYEE"));
            model.addAttribute("statuses", List.of("ACTIVE", "INACTIVE", "LOCKED", "DISABLED"));
            return "user-edit";
        }

        userManagementService.updateUser(id, updateUserDto, authentication.getName());
        return "redirect:/users?updated";
    }

    @PostMapping("/reset-password/{id}")
    public String resetPassword(@PathVariable Long id, Authentication authentication) {
        userManagementService.resetPassword(id, authentication.getName());
        return "redirect:/users?passwordReset";
    }

    @PostMapping("/activate/{id}")
    public String activateUser(@PathVariable Long id, Authentication authentication) {
        userManagementService.activateUser(id, authentication.getName());
        return "redirect:/users?activated";
    }

    @PostMapping("/deactivate/{id}")
    public String deactivateUser(@PathVariable Long id, Authentication authentication) {
        userManagementService.deactivateUser(id, authentication.getName());
        return "redirect:/users?deactivated";
    }

    @PostMapping("/unlock/{id}")
    public String unlockUser(@PathVariable Long id, Authentication authentication) {
        userManagementService.unlockUser(id, authentication.getName());
        return "redirect:/users?unlocked";
    }

    @PostMapping("/lock/{id}")
    public String lockUser(@PathVariable Long id, Authentication authentication) {
        userManagementService.lockUser(id, authentication.getName());
        return "redirect:/users?locked";
    }

    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id, Authentication authentication, Model model) {
        try {
            log.info("Deleting user with id={} by user={}", id, authentication.getName());
            userManagementService.deleteUser(id, authentication.getName());
            log.info("User with id={} deleted successfully", id);
            return "redirect:/users?deleted";
        } catch (Exception e) {
            log.error("Error deleting user with id={}: {}", id, e.getMessage(), e);
            model.addAttribute("error", "Error deleting user: " + e.getMessage());
            return "error";
        }
    }

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        model.addAttribute("user", userManagementService.getUserByUsername(authentication.getName()));
        return "user-profile";
    }

    @GetMapping("/change-password")
    public String changePasswordForm(Model model) {
        model.addAttribute("changePasswordDto", new ChangePasswordDto());
        return "change-password";
    }

    @PostMapping("/change-password")
    public String changePassword(@Valid @ModelAttribute("changePasswordDto") ChangePasswordDto changePasswordDto,
                                 BindingResult bindingResult,
                                 Authentication authentication,
                                 Model model) {
        if (bindingResult.hasErrors()) {
            return "change-password";
        }

        userManagementService.changePassword(authentication.getName(), changePasswordDto);
        return "redirect:/users/profile?passwordChanged";
    }
}
