package com.icbt.msc.PersonalFinancePro.config;

import com.icbt.msc.PersonalFinancePro.role.Role;
import com.icbt.msc.PersonalFinancePro.role.RoleRepo;
import com.icbt.msc.PersonalFinancePro.taxConfig.TaxConfig;
import com.icbt.msc.PersonalFinancePro.taxConfig.TaxConfigRepo;
import com.icbt.msc.PersonalFinancePro.taxType.TaxRepo;
import com.icbt.msc.PersonalFinancePro.taxType.TaxType;
import com.icbt.msc.PersonalFinancePro.user.User;
import com.icbt.msc.PersonalFinancePro.user.UserRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;
import java.util.Collections;

@Configuration
public class StartupConfig {

    @Bean
    public CommandLineRunner runner(RoleRepo roleRepository, UserRepo userRepository, TaxRepo taxRepo, TaxConfigRepo taxConfigRepo) {
        return args -> {

            // Add roles if they don't exist
            if (roleRepository.findByName("ADMIN").isEmpty()) {
                roleRepository.save(Role.builder().name("ADMIN").build());
            }

            if (roleRepository.findByName("USER").isEmpty()) {
                roleRepository.save(Role.builder().name("USER").build());
            }

            // Add admin user if it doesn't exist
            if (userRepository.findByEmail("admin@admin.com").isEmpty()) {
                Role adminRole = roleRepository.findByName("ADMIN").orElseThrow(() -> new RuntimeException("Admin role not found"));
                BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
                String encodedPassword = encoder.encode("admin123");

                User admin = User.builder()
                        .name("Admin")
                        .email("admin@admin.com")
                        .password(encodedPassword)
                        .createdDate(LocalDateTime.now())
                        .enabled(true)
                        .accountLocked(false)
                        .roles(Collections.singletonList(adminRole))
                        .status(true)
                        .forgotPasswordStatus(false)
                        .build();
                userRepository.save(admin);
            }

            // Add default TaxType if not exists
            if (taxRepo.count() == 0) {
                TaxType taxType = TaxType.builder()
                        .taxTypeName("IIT")
                        .dateCreated(LocalDateTime.now())
                        .dateUpdated(LocalDateTime.now())
                        .build();
                taxRepo.save(taxType);
                System.out.println("First TaxType record inserted: " + taxType);
            }

            // Insert TaxSlabs if TaxConfig table is empty
            if (taxConfigRepo.count() == 0) {

                // Fetch the default tax type
                TaxType incomeTax = taxRepo.findById(1).orElseThrow(() -> new RuntimeException("Income Tax type not found"));

                // Add TaxConfig slabs
                taxConfigRepo.save(TaxConfig.builder()
                        .taxType(incomeTax)
                        .lowerRange(0.00)
                        .upperRange(1_800_000.00)
                        .taxPercentage(0.00)
                        .dateCreated(LocalDateTime.now())
                        .dateUpdated(LocalDateTime.now())
                        .build());

                taxConfigRepo.save(TaxConfig.builder()
                        .taxType(incomeTax)
                        .lowerRange(1_800_001.00)
                        .upperRange(2_800_000.00)
                        .taxPercentage(6.00)
                        .dateCreated(LocalDateTime.now())
                        .dateUpdated(LocalDateTime.now())
                        .build());

                taxConfigRepo.save(TaxConfig.builder()
                        .taxType(incomeTax)
                        .lowerRange(2_800_001.00)
                        .upperRange(3_300_00.00)
                        .taxPercentage(18.00)
                        .dateCreated(LocalDateTime.now())
                        .dateUpdated(LocalDateTime.now())
                        .build());

                taxConfigRepo.save(TaxConfig.builder()
                        .taxType(incomeTax)
                        .lowerRange(3_300_001.00)
                        .upperRange(3_800_000.00)
                        .taxPercentage(24.00)
                        .dateCreated(LocalDateTime.now())
                        .dateUpdated(LocalDateTime.now())
                        .build());

                taxConfigRepo.save(TaxConfig.builder()
                        .taxType(incomeTax)
                        .lowerRange(3_800_00.001)
                        .upperRange(4_300_000.00)
                        .taxPercentage(30.00)
                        .dateCreated(LocalDateTime.now())
                        .dateUpdated(LocalDateTime.now())
                        .build());

                taxConfigRepo.save(TaxConfig.builder()
                        .taxType(incomeTax)
                        .lowerRange(4_300_001.00)
                        .upperRange(-1.00)
                        .taxPercentage(36.00)
                        .dateCreated(LocalDateTime.now())
                        .dateUpdated(LocalDateTime.now())
                        .build());

                System.out.println("Tax slabs inserted successfully");
            }
        };
    }
}
