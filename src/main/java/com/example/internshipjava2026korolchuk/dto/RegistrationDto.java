package com.example.internshipjava2026korolchuk.dto;

import com.example.internshipjava2026korolchuk.entity.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistrationDto(
        @NotBlank
        @Size(min = 7, max = 25, message = "Длина логина должна быть от 7 до 25 символов")
        @Pattern(
                regexp = "^[a-zA-Z0-9_]+$",
                message = "Логин может состоять только из цифр и букв"
        )
        String login,

        @NotBlank(message = "Пароль не может быть пустым")
        @Size(min = 8, max = 32, message = "Длина пароля должна быть от 8 до 32 символов")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[\\W_]).{8,}$",
                message = "Пароль должен содержать строчную и заглавную буквы, цифру и спецсимвол"
        )
        String password,

        @NotNull
        UserRole role
) {
}