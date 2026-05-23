package com.marketplace.marketplace.controller;

import com.marketplace.marketplace.dto.UserResponse;
import com.marketplace.marketplace.model.User;
import com.marketplace.marketplace.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<User> users = userRepository.findAll();
        List<UserResponse> response = users.stream().map(user -> {
            UserResponse r = new UserResponse();
            r.setId(user.getId());
            r.setName(user.getName());
            r.setEmail(user.getEmail());
            r.setRole(user.getRole().name());
            r.setStatus(user.getStatus().name());
            r.setCreatedAt(user.getCreatedAt());
            return r;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }
}