package com.ajaia.collabdocs.config;

import com.ajaia.collabdocs.model.User;
import com.ajaia.collabdocs.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            log.info("Seeding test users...");
            
            List<User> users = List.of(
                User.builder()
                    .email("alice@test.com")
                    .password(passwordEncoder.encode("password123"))
                    .name("Alice Johnson")
                    .build(),
                User.builder()
                    .email("bob@test.com")
                    .password(passwordEncoder.encode("password123"))
                    .name("Bob Smith")
                    .build(),
                User.builder()
                    .email("charlie@test.com")
                    .password(passwordEncoder.encode("password123"))
                    .name("Charlie Brown")
                    .build()
            );
            
            userRepository.saveAll(users);
            log.info("Test users seeded successfully!");
        }
    }
}
