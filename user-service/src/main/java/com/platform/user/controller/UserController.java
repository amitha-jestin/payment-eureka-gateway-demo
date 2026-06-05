package com.platform.user.controller;

import com.platform.user.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * UserController exposes basic user endpoints.
 *
 * The "served-by" field in every response shows which instance (port) handled
 * the request — start two instances to see the gateway round-robin between them.
 */
@RestController
@RequestMapping("/users")
public class UserController {

    @Value("${server.port}")
    private int port;

    private static final List<User> USERS = List.of(
            new User(1L, "Alice Johnson", "alice@platform.com"),
            new User(2L, "Bob Smith",     "bob@platform.com"),
            new User(3L, "Carol White",   "carol@platform.com")
    );

    @GetMapping
    public Map<String, Object> getAllUsers() {
        return Map.of(
                "service",   "user-service",
                "served-by", "localhost:" + port,
                "users",     USERS
        );
    }

    @GetMapping("/{id}")
    public Map<String, Object> getUserById(@PathVariable Long id) {
        User user = USERS.stream()
                .filter(u -> u.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("User not found: " + id));

        return Map.of(
                "service",   "user-service",
                "served-by", "localhost:" + port,
                "user",      user
        );
    }
}
