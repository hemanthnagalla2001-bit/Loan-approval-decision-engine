package com.loan.engine.service;

import com.loan.engine.dto.auth.AuthResponse;
import com.loan.engine.dto.auth.LoginRequest;
import com.loan.engine.dto.auth.RegisterRequest;
import com.loan.engine.entity.User;
import com.loan.engine.exception.DuplicateResourceException;
import com.loan.engine.repository.UserRepository;
import com.loan.engine.security.JwtTokenProvider;
import com.loan.engine.security.SecurityUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("A user with email " + request.getEmail() + " already exists");
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .build();

        User saved = userRepository.save(user);

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                new SecurityUser(saved), null, new SecurityUser(saved).getAuthorities());
        String token = jwtTokenProvider.generateToken(authentication);

        return buildAuthResponse(saved, token);
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        SecurityUser principal = (SecurityUser) authentication.getPrincipal();
        String token = jwtTokenProvider.generateToken(authentication);

        return buildAuthResponse(principal.getUser(), token);
    }

    private AuthResponse buildAuthResponse(User user, String token) {
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}
