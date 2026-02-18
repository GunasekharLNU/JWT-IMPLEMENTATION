package com.example.JWT_Implementation.Controller;

import com.example.JWT_Implementation.Model.User;
import com.example.JWT_Implementation.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
public class UserController {
    @Autowired
    private UserService service;

    @PostMapping("/register")
    public User register(@RequestBody User user) {
        return service.create(user);
    }

    @PostMapping("/login") // Changed to POST for better security
    public String login(@RequestBody User user) {
        return service.validate(user);
    }

    @GetMapping("/hello")
    public String greet() {
        return "Hello World! Your token works!";
    }
}