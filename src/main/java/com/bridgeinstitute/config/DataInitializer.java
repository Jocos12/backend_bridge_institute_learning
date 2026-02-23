package com.bridgeinstitute.config;

import com.bridgeinstitute.entity.Role;
import com.bridgeinstitute.entity.User;
import com.bridgeinstitute.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.findByEmail("admin@bridgeinstitute.com").isEmpty()) {
            User admin = User.builder()
                    .firstName("Admin")
                    .lastName("Bridge Institute")
                    .email("admin@bridgeinstitute.com")
                    .password(passwordEncoder.encode("Admin@123"))
                    .role(Role.ADMIN)
                    .verified(true)
                    .preferredLanguage("en")
                    .build();
            userRepository.save(admin);
            System.out.println("Default admin user created: admin@bridgeinstitute.com / Admin@123");
        }
    }
}
