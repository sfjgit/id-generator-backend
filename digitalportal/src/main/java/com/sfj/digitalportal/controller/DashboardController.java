package com.sfj.digitalportal.controller;

import com.sfj.digitalportal.dto.UserDto;
import com.sfj.digitalportal.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final UserService userService;

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        if (authentication == null || authentication.getName() == null) {
            return "redirect:/login?invalid=true";
        }

        String username = authentication.getName();
        UserDto userDto = userService.findByUsername(username).orElse(null);

        if (userDto == null) {
            return "redirect:/login?invalid=true";
        }

        model.addAttribute("userName", userDto.getName());
        model.addAttribute("loggedInUser", userDto);
        model.addAttribute("applications", getApplications(userDto.getRole()));

        return "dashboard";
    }

    private List<ApplicationCard> getApplications(String role) {
        var applications = new java.util.ArrayList<ApplicationCard>(List.of(
                new ApplicationCard("NM(Naan Mudhalvan) ID CARD ", "Generate Naan Mudhalvan ID Cards", "", "http://localhost:8081"),
                new ApplicationCard("SFJ/ bSkilling ID CARD", "Generate employee ID Cards", "", "http://localhost:8082"),
                new ApplicationCard("VISITING CARD", "Generate employee visiting cards", "", "http://localhost:8083"),
                new ApplicationCard("SIGNATURE CARD", "Generate Signature Cards", "", "http://localhost:8084")
        ));

        if (role != null && (role.equals("SUPER_ADMIN") || role.equals("ADMIN") || role.equals("HR"))) {
            applications.add(new ApplicationCard("User Management", "Manage enterprise user accounts", "", "/users"));
        }

        return applications;
    }

    private static final class ApplicationCard {
        private final String name;
        private final String description;
        private final String logoUrl;
        private final String url;

        public ApplicationCard(String name, String description, String logoUrl, String url) {
            this.name = name;
            this.description = description;
            this.logoUrl = logoUrl;
            this.url = url;
        }

        public String getName() {
            return name;
        }

        public String getDescription() {
            return description;
        }

        public String getLogoUrl() {
            return logoUrl;
        }

        public String getUrl() {
            return url;
        }
    }
}
