package com.example.internshipjava2026korolchuk.security;

import com.example.internshipjava2026korolchuk.entity.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SecurityUtils {

    public static List<String> extractRoles(UserDetails userDetails) {
        return userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
    }

    public static List<UserRole> getCurrentUserRoles(UserDetails userDetails) {
        return extractRoles(userDetails).stream()
                .map(x -> {
                    if (x.startsWith("ROLE_")) {
                        x = x.replace("ROLE_", "");
                    }

                    return UserRole.valueOf(x);
                })
                .toList();
    }

    public static boolean isCurrentUserAdmin(UserDetails userDetails) {
        List<UserRole> roles = getCurrentUserRoles(userDetails);

        return roles.stream()
                .anyMatch(x -> x == UserRole.ADMIN);
    }
}
