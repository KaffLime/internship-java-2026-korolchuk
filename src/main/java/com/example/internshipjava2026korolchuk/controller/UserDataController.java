package com.example.internshipjava2026korolchuk.controller;

import com.example.internshipjava2026korolchuk.dto.RegistrationDto;
import com.example.internshipjava2026korolchuk.entity.UserRole;
import com.example.internshipjava2026korolchuk.service.UserDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Authentication")
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserDataController {

    private final UserDataService userDataService;

    @Tag(name = "Create")
    @Operation(summary = "Create user")
    @PostMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@PathVariable Long id, @Valid @RequestBody RegistrationDto request) {
        userDataService.register(id, request);
    }

    @Tag(name = "Update")
    @Operation(summary = "Update user role by user id")
    @PatchMapping(value = "/{id}/role", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public void changeRole(
            @PathVariable Long id, @RequestParam(name = "role") UserRole newRole, @AuthenticationPrincipal Jwt jwt
    ) {
        userDataService.changeRole(id, newRole, jwt);
    }

    @Tag(name = "Delete")
    @Operation(summary = "Delete user by id")
    @DeleteMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        userDataService.delete(id);
    }
}
