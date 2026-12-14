
package com.example.demo.config;

import com.example.demo.entity.Admin;
import com.example.demo.repository.AdminRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    // Password Encryption
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Encode legacy plaintext admin password if necessary
    @Bean
    public CommandLineRunner encodeAdminPassword(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            Admin admin = adminRepository.findByUsername("admin")
                    .orElse(null);

            if (admin != null
                    && admin.getPassword() != null
                    && !admin.getPassword().startsWith("$2")) {

                admin.setPassword(
                        passwordEncoder.encode(admin.getPassword())
                );

                adminRepository.save(admin);

                System.out.println(
                        "Admin password encoded successfully!"
                );
            }
        };
    }

    // Spring Security Configuration
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http

                // Authorization
                .authorizeHttpRequests(auth -> auth

                        // Public URLs
                        .requestMatchers(
                                "/login",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/error",
                                "/error/**"
                        ).permitAll()

                        // Only ADMIN can access protected pages
                        .anyRequest().hasRole("ADMIN")
                )

                // Login Configuration
                .formLogin(form -> form

                        .loginPage("/login")

                        .successHandler((request, response, authentication) -> {

                            request.getSession().setAttribute(
                                    "loggedInUser",
                                    authentication.getName()
                            );

                            response.sendRedirect("/");
                        })

                        .failureUrl("/login?error")
                        .permitAll()
                )

                // Logout Configuration
                .logout(logout -> logout

                        .logoutUrl("/logout")

                        .invalidateHttpSession(true)

                        .clearAuthentication(true)

                        .deleteCookies("JSESSIONID")

                        .logoutSuccessUrl("/login?logout")

                        .permitAll()
                )

                // Session Management
                .sessionManagement(session -> session

                        .sessionFixation(fixation -> fixation.migrateSession())
                );

        // CSRF protection remains enabled.
        return http.build();
    }
}
