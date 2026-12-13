package com.aneesh.rest.secure;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SeedUsers {

    @Bean
    CommandLineRunner seed(AppUserRepository users, PasswordEncoder encoder,
                           @Value("${app.seed.password}") String password) {
        return args -> {
            users.save(new AppUser("alice", encoder.encode(password), "USER"));
            users.save(new AppUser("bob", encoder.encode(password), "USER,ADMIN"));
        };
    }
}
