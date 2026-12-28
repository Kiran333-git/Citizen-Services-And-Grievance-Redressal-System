package com.cms.core.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/auth") // Keeps all your authentication routes organized under /auth
public class AuthenticationController {

    @GetMapping("/staff-login")
    public String showStaffLoginPage(@RequestParam(value = "error", required = false) String error,
                                     @RequestParam(value = "logout", required = false) String logout,
                                     Model model) {
        if (error != null) {
            model.addAttribute("securityError", "Access Denied: Invalid Username or Password.");
        }
        if (logout != null) {
            model.addAttribute("securityMessage", "You have been logged out successfully.");
        }
        return "auth/staff-login";
    }
}