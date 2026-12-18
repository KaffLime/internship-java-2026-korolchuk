package com.example.internshipjava2026korolchuk.service;

import com.example.internshipjava2026korolchuk.dto.RegistrationDto;
import com.example.internshipjava2026korolchuk.entity.Employee;
import com.example.internshipjava2026korolchuk.entity.UserData;
import com.example.internshipjava2026korolchuk.entity.UserRole;
import com.example.internshipjava2026korolchuk.exception.UserAlreadyExistsException;
import com.example.internshipjava2026korolchuk.repository.EmployeeRepository;
import com.example.internshipjava2026korolchuk.repository.UserDataRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserDataService {

    private final PasswordEncoder passwordEncoder;
    private final UserDataRepository userDataRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional
    public void register(Long id, RegistrationDto request) {
        if (userDataRepository.existsByLogin(request.login())) {
            throw new UserAlreadyExistsException("Логин занят");
        }

        UserData user = new UserData();
        user.setLogin(request.login());
        String encodedPassword = passwordEncoder.encode(request.password());
        user.setPassword(encodedPassword);
        user.setRole(request.role());

        Employee emp = employeeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Сотрудник с id '" + id + "' не найден"));

        user.setEmployee(emp);

        userDataRepository.save(user);
    }

    @Transactional
    public void changeRole(Long id, UserRole newRole, Jwt jwt) {
        String adminLogin = jwt.getSubject();

        UserData user = userDataRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с id '" + id + "' не найден"));

        if (user.getLogin().equals(adminLogin)) {
            throw new IllegalArgumentException("Нельзя менять свою роль");
        }

        if (user.getRole() == newRole) {
            throw new IllegalArgumentException("Требуемая роль уже установлена");
        }

        if (newRole == UserRole.USER && userDataRepository.countByRole(UserRole.ADMIN) <= 1) {
            throw new IllegalArgumentException("В системе должен оставаться хотя бы один администратор");
        }

        user.setRole(newRole);
        user.setTokenVersion(user.getTokenVersion() + 1);

        userDataRepository.save(user);
    }

    @Transactional
    public void delete(Long id) {
        if (userDataRepository.countByRole(UserRole.ADMIN) <= 1) {
            throw new IllegalArgumentException("В системе должен оставаться хотя бы один администратор");
        }

        UserData user = userDataRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с id '" + id + "' не найден"));

        userDataRepository.delete(user);
    }

    public UserData fromUserDetails(UserDetails userDetails) {
        String login = userDetails.getUsername();

        return userDataRepository.findByLogin(login)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с логином '" + login + "' не найден"));
    }

    public boolean isCurrentUser(Long targetId, UserDetails userDetails) {
        UserData userData = fromUserDetails(userDetails);
        Long empId = userData.getEmployee().getId();

        return empId.equals(targetId);
    }
}
