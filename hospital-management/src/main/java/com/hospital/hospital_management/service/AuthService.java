package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.LoginRequest;
import com.hospital.hospital_management.dto.LoginResponse;
import com.hospital.hospital_management.dto.RegisterRequest;
import com.hospital.hospital_management.dto.RegisterResponse;
import com.hospital.hospital_management.entity.User;
import com.hospital.hospital_management.enums.Role;
import com.hospital.hospital_management.repository.UserRepository;
import com.hospital.hospital_management.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public RegisterResponse registerUser(RegisterRequest request) {
        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email is already registered");
        }


        User user = User.builder()
                .firstName(request.getFirstName().trim())
                .lastName((request.getLastName().trim()))
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber().trim())// hashes the password before storing it
                .role(Role.PATIENT)
                .enabled(true)
                .build();

        User savedUser = userRepository.save(user);

        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getEmail(),
                savedUser.getPhoneNumber(),
                "User registered successfully"
        );

    }

    public LoginResponse login(LoginRequest request) {

        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

       User user = userRepository.findByEmail(authentication.getName())
               .orElseThrow(() -> new RuntimeException("User not found"));

       String token = jwtService.generateToken(user.getEmail(), user.getRole());

       String role = "ROLE_" + user.getRole().name();

       return new LoginResponse(
                token,
                user.getEmail(),
                role
        );
    }
}
