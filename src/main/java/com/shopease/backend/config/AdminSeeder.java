package com.shopease.backend.config;

import com.shopease.backend.entity.Role;
import com.shopease.backend.entity.User;
import com.shopease.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
<<<<<<< HEAD
import org.springframework.beans.factory.annotation.Value;
=======
>>>>>>> c1202db584f646ba2e2e17394072ebcd73f57856
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

<<<<<<< HEAD
    @Value("${app.admin.password}")
    private String adminPassword;

=======
>>>>>>> c1202db584f646ba2e2e17394072ebcd73f57856
    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@shopease.com")) {
            userRepository.save(User.builder()
                    .name("Admin")
                    .email("admin@shopease.com")
<<<<<<< HEAD
                    .password(passwordEncoder.encode(adminPassword))
=======
                    .password(passwordEncoder.encode("Admin@123"))
>>>>>>> c1202db584f646ba2e2e17394072ebcd73f57856
                    .role(Role.ADMIN)
                    .build());
        }
    }
<<<<<<< HEAD
}
=======
}
>>>>>>> c1202db584f646ba2e2e17394072ebcd73f57856
