package br.com.academicportal.service;

import br.com.academicportal.domain.entity.AppUser;
import br.com.academicportal.domain.enums.Role;
import br.com.academicportal.dto.AuthResponse;
import br.com.academicportal.dto.LoginRequest;
import br.com.academicportal.dto.RefreshTokenRequest;
import br.com.academicportal.dto.RegisterRequest;
import br.com.academicportal.dto.UserProfileResponse;
import br.com.academicportal.exception.DuplicateResourceException;
import br.com.academicportal.exception.ResourceNotFoundException;
import br.com.academicportal.repository.AppUserRepository;
import br.com.academicportal.security.JwtService;
import io.jsonwebtoken.Claims;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(AppUserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        AppUser user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .filter(AppUser::isActive)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("An account with this email already exists");
        }
        AppUser user = new AppUser(
                request.name().trim(),
                normalizedEmail,
                passwordEncoder.encode(request.password()),
                Role.STUDENT
        );
        AppUser saved = userRepository.save(user);
        return issueTokens(saved);
    }

    @Transactional(readOnly = true)
    public AuthResponse refresh(RefreshTokenRequest request) {
        if (!jwtService.isValidRefreshToken(request.refreshToken())) {
            throw new BadCredentialsException("Invalid or expired refresh token");
        }
        Claims claims = jwtService.parseToken(request.refreshToken());
        AppUser user = userRepository.findByEmailIgnoreCase(claims.getSubject())
                .filter(AppUser::isActive)
                .orElseThrow(() -> new BadCredentialsException("User not found or inactive"));
        return issueTokens(user);
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUser(String email) {
        AppUser user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
        return UserProfileResponse.from(user);
    }

    private AuthResponse issueTokens(AppUser user) {
        String access = jwtService.generateAccessToken(user);
        String refresh = jwtService.generateRefreshToken(user);
        return new AuthResponse(
                access,
                refresh,
                "Bearer",
                jwtService.getAccessTokenExpirationSeconds(),
                UserProfileResponse.from(user)
        );
    }
}
