package com.example.internshipjava2026korolchuk.repository;

import com.example.internshipjava2026korolchuk.entity.UserData;
import com.example.internshipjava2026korolchuk.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserDataRepository extends JpaRepository<UserData, Long> {

    Optional<UserData> findByLogin(String login);

    boolean existsByLogin(String login);

    int countByRole(UserRole role);
}
