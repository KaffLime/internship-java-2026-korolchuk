package com.example.internshipjava2026korolchuk.config;

import com.example.internshipjava2026korolchuk.entity.UserData;
import com.example.internshipjava2026korolchuk.entity.UserRole;
import com.example.internshipjava2026korolchuk.repository.UserDataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FirstAdminInit implements CommandLineRunner {

    private final PasswordEncoder passwordEncoder;
    private final UserDataRepository userDataRepository;

    @Value("${app.admin.login}")
    private String login;

    @Value("${app.admin.password}")
    private String password;

    @Override
    public void run(String... args) {
        if (password == null || password.isBlank() || login == null || login.isBlank()) {
            return;
        }

        if (userDataRepository.existsByLogin(login)) {
            return;
        }

        UserData admin = new UserData();
        admin.setLogin(login);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRole(UserRole.ADMIN);

        userDataRepository.save(admin);
    }
}
