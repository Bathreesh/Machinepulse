package com.machinepulse.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Serves Thymeleaf HTML pages.
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/vibration-dashboard")
    public String vibrationDashboard() {
        return "vibration-dashboard";
    }

    @GetMapping("/temperature-dashboard")
    public String temperatureDashboard() {
        return "temperature-dashboard";
    }

    @GetMapping("/motor-dashboard")
    public String motorDashboard() {
        return "motor-dashboard";
    }
}
