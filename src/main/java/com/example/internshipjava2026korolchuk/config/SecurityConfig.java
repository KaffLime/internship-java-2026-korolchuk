package com.example.internshipjava2026korolchuk.config;

import com.example.internshipjava2026korolchuk.entity.TokenType;
import com.example.internshipjava2026korolchuk.entity.UserRole;
import jakarta.servlet.http.Cookie;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

@EnableWebSecurity
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(UserDetailsService detailsService, PasswordEncoder encoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(detailsService);
        provider.setPasswordEncoder(encoder);

        return new ProviderManager(provider);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) {
        http.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(
                        auth -> auth
                                .requestMatchers("/api/v1/session/authenticate")
                                .permitAll()
                                .requestMatchers("/api/v1/session/refresh")
                                .hasAuthority("SCOPE_REFRESH")
                                .requestMatchers("/api/v1/session/register")
                                .hasRole(UserRole.ADMIN.name())
                                .requestMatchers(HttpMethod.POST, "/api/v1/departments")
                                .hasRole(UserRole.ADMIN.name())
                                .requestMatchers(HttpMethod.PUT, "/api/v1/departments/{id}")
                                .hasRole(UserRole.ADMIN.name())
                                .requestMatchers(HttpMethod.DELETE, "/api/v1/departments/{id}")
                                .hasRole(UserRole.ADMIN.name())
                                .requestMatchers(HttpMethod.POST, "/api/v1/employees")
                                .hasRole(UserRole.ADMIN.name())
                                .requestMatchers(HttpMethod.PUT, "/api/v1/employees/{id}")
                                .hasRole(UserRole.ADMIN.name())
                                .requestMatchers(HttpMethod.DELETE, "/api/v1/employees/{id}")
                                .hasRole(UserRole.ADMIN.name())
                                .requestMatchers("/api/v1/travel-requests/{id}/status")
                                .hasRole(UserRole.ADMIN.name())
                                .requestMatchers(HttpMethod.PATCH, "/api/v1/history/{id}")
                                .hasRole(UserRole.ADMIN.name())
                                .anyRequest().hasAnyRole(UserRole.ADMIN.name(), UserRole.USER.name())
                )
                .sessionManagement(
                        sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .oauth2ResourceServer(oauth -> oauth
                        .bearerTokenResolver(bearerTokenResolver())
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtConverter())));

        return http.build();
    }

    private JwtAuthenticationConverter jwtConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            String type = jwt.getClaimAsString("type");

            if (type.equals(TokenType.REFRESH.name())) {
                return List.of(new SimpleGrantedAuthority("SCOPE_REFRESH"));
            }

            List<String> rolesClaim = jwt.getClaim("roles");

            if (rolesClaim == null) {
                return List.of();
            }

            return rolesClaim.stream()
                    .<GrantedAuthority>map(SimpleGrantedAuthority::new)
                    .toList();
        });

        return converter;
    }

    private BearerTokenResolver bearerTokenResolver() {
        DefaultBearerTokenResolver defaultResolver = new DefaultBearerTokenResolver();

        return request -> {
            if (request.getRequestURI().endsWith("/session/refresh")) {
                if (request.getCookies() != null) {
                    for (Cookie cookie : request.getCookies()) {
                        if (cookie.getName().equals("refresh_token")) {
                            return cookie.getValue();
                        }
                    }
                }
                return null;
            }

            return defaultResolver.resolve(request);
        };
    }
}
