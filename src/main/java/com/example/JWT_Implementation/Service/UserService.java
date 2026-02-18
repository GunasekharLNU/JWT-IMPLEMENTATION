package com.example.JWT_Implementation.Service;

import com.example.JWT_Implementation.Model.User;
import com.example.JWT_Implementation.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private UserRepository repository;

    @Autowired
    private JWTService jwtService;

    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public User create(User user) {
        user.setPassword(encoder.encode(user.getPassword()));
        return repository.save(user);
    }

    public String validate(User user) {
        User newUser = repository.findByUsername(user.getUsername());
        if (newUser != null && encoder.matches(user.getPassword(), newUser.getPassword())) {
            return jwtService.generateToken(user.getUsername());
        }
        return "Failure";
    }
}