package com.raghav.booking_system.Config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.raghav.booking_system.Entity.Role;
import com.raghav.booking_system.Entity.User;
import com.raghav.booking_system.Repository.UserRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository, PasswordEncoder passwordEncoder) {

        return args -> {

            //Create Admin User
            if (!userRepository.existsByEmail("admin@gmail.com")) {

                User admin = new User();
                admin.setName("Admin");
                admin.setEmail("admin@gmail.com");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole(Role.ADMIN);

                userRepository.save(admin);
            }

            //Create Normal User 1
            if (!userRepository.existsByEmail("user@gmail.com")) {

                User user = new User();
                user.setName("User");
                user.setEmail("user1@gmail.com");
                user.setPassword(passwordEncoder.encode("user1123"));
                user.setRole(Role.USER);

                userRepository.save(user);
            }
            
            
            if (!userRepository.existsByEmail("user2@gmail.com")) {

                User user = new User();
                user.setName("User2");
                user.setEmail("user2@gmail.com");
                user.setPassword(passwordEncoder.encode("user2123"));
                user.setRole(Role.USER);

                userRepository.save(user);
            }
            
            if (!userRepository.existsByEmail("user3@gmail.com")) {

                User user = new User();
                user.setName("User3");
                user.setEmail("user3@gmail.com");
                user.setPassword(passwordEncoder.encode("user3123"));
                user.setRole(Role.USER);

                userRepository.save(user);
            }
        };
    }
}