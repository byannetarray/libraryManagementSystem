package com.example.demo.services;

import com.example.demo.dto.LoginRequest;
import com.example.demo.models.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;

    public String login(LoginRequest loginRequest) {
        Optional<User> user = userRepository.findByUsername(loginRequest.getUsername());
        if (user.isPresent() && user.get().getPassword().equals(loginRequest.getPassword())) {
            return "Login Successful. Role: " + user.get().getRole();
        }
        return "Access Denied";
    }

    public void registerInitialUsers() {
        if (userRepository.count() == 0) {
            User librarian = new User();
            librarian.setUsername("admin");
            librarian.setPassword("password");
            librarian.setRole("LIBRARIAN");
            userRepository.save(librarian);

            User student = new User();
            student.setUsername("student");
            student.setPassword("password");
            student.setRole("STUDENT");
            userRepository.save(student);
        }
    }
}
