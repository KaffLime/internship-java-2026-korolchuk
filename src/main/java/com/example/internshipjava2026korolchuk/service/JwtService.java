package com.example.internshipjava2026korolchuk.service;

import com.example.internshipjava2026korolchuk.dto.AuthenticationDto;
import com.example.internshipjava2026korolchuk.dto.TokensDto;
import com.example.internshipjava2026korolchuk.entity.TokenType;
import com.example.internshipjava2026korolchuk.entity.UserData;
import com.example.internshipjava2026korolchuk.repository.UserDataRepository;
import com.example.internshipjava2026korolchuk.security.SecurityUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtEncoder encoder;
    private final UserDataService userDataService;
    private final UserDataRepository userDataRepository;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;

    @Value("${jwt.issuer}")
    private String issuer;

    @Value("${jwt.access.ttl-minutes}")
    private long accessTtlMinutes;

    @Value("${jwt.refresh.ttl-days}")
    private long refreshTtlDays;

    @Transactional(readOnly = true)
    public TokensDto authenticate(AuthenticationDto request) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.login(), request.password())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        return buildTokens(userDetails);
    }

    @Transactional
    public TokensDto refresh(Jwt jwt) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(jwt.getSubject());

        UserData user = userDataService.fromUserDetails(userDetails);
        user.setTokenVersion(user.getTokenVersion() + 1);
        userDataRepository.save(user);

        return buildTokens(userDetails);
    }

    @Transactional
    public void logout(Jwt jwt) {
        String login = jwt.getSubject();
        UserData user = userDataRepository.findByLogin(login)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с логином '" + login + "' не найден"));
        user.setTokenVersion(user.getTokenVersion() + 1);

        userDataRepository.save(user);
    }

    private String generateAccessToken(UserData user, List<String> roles) {
        return generateToken(user, accessTtlMinutes, TokenType.ACCESS, roles);
    }

    private String generateRefreshToken(UserData user, List<String> roles) {
        return generateToken(user, refreshTtlDays * 24 * 60, TokenType.REFRESH, roles);
    }

    private TokensDto buildTokens(UserDetails userDetails) {
        UserData user = userDataService.fromUserDetails(userDetails);
        List<String> roles = SecurityUtils.extractRoles(userDetails);

        String accessJwt = generateAccessToken(user, roles);
        String refreshJwt = generateRefreshToken(user, roles);

        return new TokensDto(accessJwt, refreshJwt);
    }

    private String generateToken(UserData user, long ttl, TokenType type, List<String> roles) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .issuedAt(now)
                .expiresAt(now.plus(Duration.ofMinutes(ttl)))
                .subject(user.getLogin())
                .claim("roles", roles)
                .claim("type", type)
                .claim("version", user.getTokenVersion())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
