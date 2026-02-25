package com.knowledge.platform.service;

import com.knowledge.platform.dto.AuthResponse;
import com.knowledge.platform.dto.LoginRequest;
import com.knowledge.platform.dto.SignupRequest;
import com.knowledge.platform.exception.DuplicateResourceException;
import com.knowledge.platform.model.User;
import com.knowledge.platform.repository.UserRepository;
import com.knowledge.platform.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtUtils jwtUtils;
        private final AuthenticationManager authenticationManager;

        @Transactional
        public AuthResponse signup(SignupRequest request) {
                if (userRepository.existsByEmail(request.getEmail())) {
                        throw new DuplicateResourceException("Email is already registered");
                }
                if (userRepository.existsByUsername(request.getUsername())) {
                        throw new DuplicateResourceException("Username is already taken");
                }

                User user = User.builder()
                                .username(request.getUsername())
                                .email(request.getEmail())
                                .password(passwordEncoder.encode(request.getPassword()))
                                .role(User.Role.USER)
                                .build();

                User savedUser = userRepository.save(user);
                log.info("New user registered: {}", savedUser.getEmail());

                UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                                .username(savedUser.getEmail())
                                .password(savedUser.getPassword())
                                .roles(savedUser.getRole().name())
                                .build();

                String token = jwtUtils.generateToken(userDetails);

                return AuthResponse.builder()
                                .token(token)
                                .type("Bearer")
                                .id(savedUser.getId())
                                .username(savedUser.getUsername())
                                .email(savedUser.getEmail())
                                .role(savedUser.getRole().name())
                                .build();
        }

        public AuthDto.AuthResponse login(AuthDto.LoginRequest request) {
                Authentication authentication = authenticationManager.authenticate(
                                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

                UserDetails userDetails = (UserDetails) authentication.getPrincipal();
                String token = jwtUtils.generateToken(userDetails);

                User user = userRepository.findByEmail(request.getEmail())
                                .orElseThrow();

                return AuthDto.AuthResponse.builder()
                                .token(token)
                                .type("Bearer")
                                .id(user.getId())
                                .username(user.getUsername())
                                .email(user.getEmail())
                                .role(user.getRole().name())
                                .build();
        }

        public User getCurrentUser(String email) {
                return userRepository.findByEmail(email)
                                .orElseThrow(() -> new RuntimeException("User not found"));
        }
}
