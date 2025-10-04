package com.fitmate.user.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RoleController {

    @GetMapping("/user/dashboard")
    public String userDashBoard() {
        return "Welcome user.";
    }

    @GetMapping("/trainer/dashboard")
    public String trainerDashBoard() {
        return "Welcome trainer.";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashBoard() {
        return "Welcome admin.";
    }
}
