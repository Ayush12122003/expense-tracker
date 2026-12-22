package com.ayush.expensetracker.config;

import com.ayush.expensetracker.entity.Role;
import com.ayush.expensetracker.entity.User;
import com.ayush.expensetracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedAdmin(UserRepository repo, PasswordEncoder encoder,
                                @Value("${app.admin.email}") String email,
                                @Value("${app.admin.password}") String password) {
        return args -> {
            if (!repo.existsByEmail(email)) {
                repo.save(new User("Admin", email, encoder.encode(password), Role.ADMIN));
            }
        };
    }
}
