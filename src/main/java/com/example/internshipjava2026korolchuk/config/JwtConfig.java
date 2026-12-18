package com.example.internshipjava2026korolchuk.config;

import com.example.internshipjava2026korolchuk.entity.UserData;
import com.example.internshipjava2026korolchuk.repository.UserDataRepository;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
public class JwtConfig {

    @Bean
    SecretKey jwtKey(@Value("${jwt.secret}") String secret) {
        if (secret.length() < 32) {
            throw new IllegalStateException("jwt.secret должен быть длиной не менее 32 символов");
        }

        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey jwtKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtKey));
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey jwtKey, @Value("${jwt.issuer}") String issuer,
                          UserDataRepository userDataRepository
    ) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        OAuth2TokenValidator<Jwt> versionValidator = jwt -> {
            String login = jwt.getSubject();
            Long tokenVersion = jwt.getClaim("version");

            UserData userData = userDataRepository.findByLogin(login)
                    .orElseThrow(() -> new EntityNotFoundException("Пользователь с логином '" + login + "' не найден"));

            boolean isValid = userData.getTokenVersion().equals(tokenVersion);

            if (!isValid) {
                return OAuth2TokenValidatorResult.failure(
                        new OAuth2Error("invalid_token", "Токен просрочен", null)
                );
            }

            return OAuth2TokenValidatorResult.success();
        };

        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(issuer),
                versionValidator
        ));

        return decoder;
    }
}
