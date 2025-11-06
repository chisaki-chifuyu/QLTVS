package com.example.library.management.auth.service;

import com.example.library.management.auth.dto.LoginRequest;
import com.example.library.management.auth.dto.LoginResponse;
import com.example.library.management.auth.dto.RegisterRequest;
import com.example.library.management.auth.model.Role;
import com.example.library.management.auth.model.User;
import com.example.library.management.auth.model.UserPrincipal;
import com.example.library.management.auth.repository.UserRepository;
import com.example.library.management.auth.util.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    public User register(RegisterRequest registerRequest){
        if (userRepository.existsByEmail(registerRequest.getEmail())){
            throw new RuntimeException("Email already exists");
        }
        User user = new User();
        user.setFirstName(registerRequest.getFirstname());
        user.setLastName(registerRequest.getLastname());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setRole(Role.ROLE_MEMBER);
        user.setEnabled(true);
        return userRepository.save(user);
    }
    public LoginResponse login(LoginRequest loginRequest){
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String accessToken = jwtTokenProvider.generateAccessToken(authentication);
        String refreshToken = jwtTokenProvider.generateRefreshToken(authentication);
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo(
                userPrincipal.id(),
                userPrincipal.email(),
                "",
                "",
                userPrincipal.getAuthorities().iterator().next().getAuthority()
        );
        return new LoginResponse(
                accessToken,
                refreshToken,
                jwtTokenProvider.getJwtExpirationMs(),
                "Bearer",
                userInfo
        );
    }
}