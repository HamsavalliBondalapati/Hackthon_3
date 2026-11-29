package com.eduassess.auth.config;

import com.eduassess.auth.model.Role;
import com.eduassess.auth.model.User;
import com.eduassess.auth.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@eduassess.com")) {
            User admin = new User();
            admin.setName("System Administrator");
            admin.setEmail("admin@eduassess.com");
            admin.setPassword(passwordEncoder.encode("Admin@123"));
            admin.setRole(Role.ADMIN);
            admin.setCreatedAt(LocalDateTime.now());
            userRepository.save(admin);
        }

        if (!userRepository.existsByEmail("student@eduassess.com")) {
            User student = new User();
            student.setName("Alice Johnson (Student)");
            student.setEmail("student@eduassess.com");
            student.setPassword(passwordEncoder.encode("Student@123"));
            student.setRole(Role.STUDENT);
            student.setCreatedAt(LocalDateTime.now());
            userRepository.save(student);
        }
    }
}
