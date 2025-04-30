package com.finance.finance_app.service;

import com.finance.finance_app.model.User;
import com.finance.finance_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository repo;
    private final PasswordEncoder encoder;

    public void register(String username, String password, String role) {
        User user = User.builder()
                .username(username)
                .password(encoder.encode(password))
                .role(role)
                .build();
        repo.save(user);
    }

    public List<User> list() {
        return repo.findAll();
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        User user = repo.findByUsername(username).orElseThrow();
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole())
                .build();
    }
}