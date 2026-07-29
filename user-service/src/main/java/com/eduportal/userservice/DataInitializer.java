package com.eduportal.userservice;

import com.eduportal.userservice.entity.Role;
import com.eduportal.userservice.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/*
 * TEACHING: CommandLineRunner runs AFTER the Spring application context is fully loaded.
 * Perfect for data seeding / initialization logic.
 *
 * We check if roles exist before inserting (idempotent).
 * This means re-starting the app doesn't duplicate the data.
 *
 * Other options for init: @PostConstruct, ApplicationRunner, @EventListener(ApplicationReadyEvent.class)
 * CommandLineRunner is simplest and most common for data initialization.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) {
        log.info("Checking and seeding initial data...");

        for (Role.RoleName roleName : Role.RoleName.values()) {
            if (roleRepository.findByName(roleName).isEmpty()) {
                roleRepository.save(new Role(roleName));
                log.info("Created role: {}", roleName);
            }
        }

        log.        info("Data initialization complete.");
    }
}
