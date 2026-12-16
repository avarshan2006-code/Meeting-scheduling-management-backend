package com.meeting.scheduling.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "Meeting Scheduling Management API is running!";
    }

    @GetMapping("/test-public")
    public String testPublic() {
        return "Public endpoint is working!";
    }
}