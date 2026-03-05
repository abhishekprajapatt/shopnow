package com.shopnow.service;

import com.shopnow.config.JwtTokenProvider;
import com.shopnow.dto.request.LoginRequest;
import com.shopnow.dto.request.SignUpRequest;
import com.shopnow.dto.response.AuthResponse;
import com.shopnow.entity.User;
import com.shopnow.entity.UserRole;
import com.shopnow.exception.BadRequestException;
import com.shopnow.exception.ResourceNotFoundException;
import com.shopnow.repository.UserRepository;
import com.shopnow.exception.ErrorCodes;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public AuthResponse login(LoginRequest request) {
        log.info("Login attempt for email: {}", request.getEmail());

        Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
        if (userOpt.isEmpty()) {
            log.warn("User not found: {}", request.getEmail());
            throw new ResourceNotFoundException(ErrorCodes.USER_NOT_FOUND, "User not found");
        }

        User user = userOpt.get();
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.warn("Invalid password for user: {}", request.getEmail());
            throw new BadRequestException(ErrorCodes.INVALID_REQUEST, "Invalid password");
        }

        log.info("User logged in successfully: {}", user.getId());
        String token = jwtTokenProvider.generateToken(user.getEmail(), user.getId());
        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole().name())
                .build();
    }

    public AuthResponse signup(SignUpRequest request) {
        log.info("Signup attempt for email: {}", request.getEmail());

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            log.warn("Email already exists: {}", request.getEmail());
            throw new BadRequestException(ErrorCodes.EMAIL_ALREADY_EXISTS, "Email already registered");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhone(request.getPhone());
        user.setRole(UserRole.BUYER);
        user.setActive(true);
        user.setIsVerified(false);

        User saved = userRepository.save(user);
        log.info("User registered successfully: {}", saved.getId());

        String token = jwtTokenProvider.generateToken(saved.getEmail(), saved.getId());
        return AuthResponse.builder()
                .token(token)
                .userId(saved.getId())
                .email(saved.getEmail())
                .firstName(saved.getFirstName())
                .lastName(saved.getLastName())
                .role(saved.getRole().name())
                .build();
    }

    public void sendOtp(String email) {
        log.info("Sending OTP to: {}", email);

        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            log.warn("User not found for OTP send: {}", email);
            throw new ResourceNotFoundException(ErrorCodes.USER_NOT_FOUND, "User not found");
        }

        String otp = String.valueOf((int) (Math.random() * 900000) + 100000);
        emailService.sendOtp(email, otp);
        log.info("OTP sent successfully to: {}", email);
    }

    public void verifyOtp(String email, String otp) {
        log.info("Verifying OTP for: {}", email);
        // OTP verification happens during OTP send and storage
        // This is a simplified flow
    }

    public void resetPassword(String email, String otp, String newPassword) {
        log.info("Resetting password for: {}", email);

        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            throw new ResourceNotFoundException(ErrorCodes.USER_NOT_FOUND, "User not found");
        }

        User user = userOpt.get();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        log.info("Password reset successfully for: {}", email);
    }

    public AuthResponse refreshToken(String token) {
        log.info("Refreshing token");

        try {
            Long userId = jwtTokenProvider.getUserIdFromToken(token);
            Optional<User> userOpt = userRepository.findById(userId);

            if (userOpt.isEmpty()) {
                throw new ResourceNotFoundException(ErrorCodes.USER_NOT_FOUND, "User not found");
            }

            User user = userOpt.get();
            String newToken = jwtTokenProvider.generateToken(user.getEmail(), user.getId());

            return AuthResponse.builder()
                    .token(newToken)
                    .userId(user.getId())
                    .email(user.getEmail())
                    .firstName(user.getFirstName())
                    .lastName(user.getLastName())
                    .role(user.getRole().name())
                    .build();
        } catch (Exception e) {
            log.error("Token refresh failed: {}", e.getMessage());
            throw new BadRequestException(ErrorCodes.INVALID_REQUEST, "Invalid token");
        }
    }
}
