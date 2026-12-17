package com.example.internshipjava2026korolchuk.controller;

import com.example.internshipjava2026korolchuk.dto.AuthenticationDto;
import com.example.internshipjava2026korolchuk.dto.TokenResponseDto;
import com.example.internshipjava2026korolchuk.dto.TokensDto;
import com.example.internshipjava2026korolchuk.service.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@Tag(name = "Authentication")
@RestController
@RequestMapping("/api/v1/session")
@RequiredArgsConstructor
public class JwtController {

    private final JwtService jwtService;

    @Value("${jwt.refresh.ttl-days}")
    private long refreshTtlDays;

    @Tag(name = "Create")
    @Operation(summary = "Generate token")
    @PostMapping(value = "/authenticate", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<TokenResponseDto> authenticate(@Valid @RequestBody AuthenticationDto request) {
        TokensDto tokens = jwtService.authenticate(request);
        String cookie = buildRefreshCookie(tokens.refreshToken(), refreshTtlDays);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie)
                .body(new TokenResponseDto(tokens.accessToken()));
    }

    @Tag(name = "Update")
    @Operation(summary = "Refresh token")
    @PostMapping(value = "/refresh", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<TokenResponseDto> refresh(@AuthenticationPrincipal Jwt jwt) {
        TokensDto tokens = jwtService.refresh(jwt);
        String cookie = buildRefreshCookie(tokens.refreshToken(), refreshTtlDays);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie)
                .body(new TokenResponseDto(tokens.accessToken()));
    }

    @Tag(name = "Update")
    @Operation(summary = "Exit user account")
    @PostMapping(value = "/logout", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Void> logout(@AuthenticationPrincipal Jwt jwt) {
        jwtService.logout(jwt);

        String cookie = buildRefreshCookie("", 0);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie)
                .build();
    }

    private String buildRefreshCookie(String refreshJwt, long maxAgeDays) {
        return ResponseCookie.from("refresh_token", refreshJwt)
                .httpOnly(true)
                .secure(true)
                .path("/api/v1/session/refresh")
                .maxAge(Duration.ofDays(maxAgeDays))
                .sameSite("Strict")
                .build()
                .toString();
    }
}
