package com.nyayAi.nyay.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.nyayAi.nyay.entity.User;
import com.nyayAi.nyay.repository.UserRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Create default admin if not exists
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .email("admin@nyayai.in")
                    .password(passwordEncoder.encode("Admin@123"))
                    .fullName("NyayAI Administrator")
                    .role(User.UserRole.ADMIN)
                    .isActive(true)
                    .build();
            userRepository.save(admin);
            System.out.println("[NyayAI] Default admin created: admin / Admin@123");
        }

        // Create default judge
        if (!userRepository.existsByUsername("judge1")) {
            User judge = User.builder()
                    .username("judge1")
                    .email("judge1@nyayai.in")
                    .password(passwordEncoder.encode("Judge@123"))
                    .fullName("Hon. Justice Rajesh Kumar")
                    .role(User.UserRole.JUDGE)
                    .isActive(true)
                    .build();
            userRepository.save(judge);
            System.out.println("[NyayAI] Default judge created: judge1 / Judge@123");
        }

        // Create default mediator
        if (!userRepository.existsByUsername("mediator1")) {
            User mediator = User.builder()
                    .username("mediator1")
                    .email("mediator1@nyayai.in")
                    .password(passwordEncoder.encode("Med@123"))
                    .fullName("Adv. Sunita Sharma")
                    .role(User.UserRole.MEDIATOR)
                    .isActive(true)
                    .build();
            userRepository.save(mediator);
            System.out.println("[NyayAI] Default mediator created: mediator1 / Med@123");
        }

        // Create demo citizen
        if (!userRepository.existsByUsername("citizen1")) {
            User citizen = User.builder()
                    .username("citizen1")
                    .email("citizen1@nyayai.in")
                    .password(passwordEncoder.encode("Citizen@123"))
                    .fullName("Ramesh Patil")
                    .role(User.UserRole.CITIZEN)
                    .phoneNumber("9876543210")
                    .isActive(true)
                    .build();
            userRepository.save(citizen);
            System.out.println("[NyayAI] Demo citizen created: citizen1 / Citizen@123");
        }
    }
}